package com.jc.appfinanzas.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jc.appfinanzas.dto.CambioDivisaDTO;
import com.jc.appfinanzas.dto.OperacionResultadoDTO;
import com.jc.appfinanzas.dto.PagoCuotaDTO;
import com.jc.appfinanzas.dto.SimulacionPrestamoDTO;
import com.jc.appfinanzas.dto.SolicitudPrestamoDTO;
import com.jc.appfinanzas.dto.TransferenciaDTO;
import com.jc.appfinanzas.entity.Cuenta;
import com.jc.appfinanzas.entity.CuotaPrestamo;
import com.jc.appfinanzas.entity.Prestamo;
import com.jc.appfinanzas.entity.Transaccion;
import com.jc.appfinanzas.repository.CuentaRepository;
import com.jc.appfinanzas.repository.CuotaPrestamoRepository;
import com.jc.appfinanzas.repository.PrestamoRepository;
import com.jc.appfinanzas.repository.TransaccionRepository;

@Service
public class OperacionesFinancierasService {

    private final CuentaRepository cuentaRepository;
    private final TransaccionRepository transaccionRepository;
    private final PrestamoRepository prestamoRepository;
    private final CuotaPrestamoRepository cuotaRepository;

    public OperacionesFinancierasService(CuentaRepository cuentaRepository,
                                         TransaccionRepository transaccionRepository,
                                         PrestamoRepository prestamoRepository,
                                         CuotaPrestamoRepository cuotaRepository) {
        this.cuentaRepository = cuentaRepository;
        this.transaccionRepository = transaccionRepository;
        this.prestamoRepository = prestamoRepository;
        this.cuotaRepository = cuotaRepository;
    }

    // =========================================================================
    // PROCESO DE NEGOCIO 1: Transferencia Atómica entre Cuentas (Intercuentas)
    // =========================================================================
    @Transactional
    public OperacionResultadoDTO transferir(TransferenciaDTO req) {
        if (req.cuentaOrigenId() == null || req.cuentaDestinoId() == null) {
            throw new IllegalArgumentException("Debe especificar la cuenta de origen y de destino.");
        }
        if (req.cuentaOrigenId().equals(req.cuentaDestinoId())) {
            throw new IllegalArgumentException("La cuenta de origen y destino no pueden ser la misma.");
        }
        if (req.monto() == null || req.monto() <= 0) {
            throw new IllegalArgumentException("El monto a transferir debe ser mayor a 0.");
        }

        Cuenta origen = cuentaRepository.findById(req.cuentaOrigenId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de origen no encontrada."));
        Cuenta destino = cuentaRepository.findById(req.cuentaDestinoId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de destino no encontrada."));

        if (!origen.getMoneda().equalsIgnoreCase(destino.getMoneda())) {
            throw new IllegalArgumentException("Las cuentas tienen monedas distintas (" + origen.getMoneda() + " y "
                    + destino.getMoneda() + "). Utilice la opción de Cambio de Divisas.");
        }

        if (origen.getSaldo() < req.monto()) {
            throw new IllegalStateException("Saldo insuficiente en la cuenta '" + origen.getNombre()
                    + "'. Saldo actual: " + origen.getSaldo() + " " + origen.getMoneda());
        }

        double nuevoSaldoOrigen = Math.round((origen.getSaldo() - req.monto()) * 100.0) / 100.0;
        double nuevoSaldoDestino = Math.round((destino.getSaldo() + req.monto()) * 100.0) / 100.0;

        origen.setSaldo(nuevoSaldoOrigen);
        destino.setSaldo(nuevoSaldoDestino);
        cuentaRepository.save(origen);
        cuentaRepository.save(destino);

        String fecha = LocalDate.now().toString();
        String detalle = (req.concepto() != null && !req.concepto().isBlank()) ? " (" + req.concepto().trim() + ")" : "";

        // Transacción 1: Débito (GASTO)
        Transaccion egreso = new Transaccion(0, "Transferencia enviada a: " + destino.getNombre() + detalle,
                req.monto(), "GASTO", "Transferencia", fecha);
        transaccionRepository.save(egreso);

        // Transacción 2: Crédito (INGRESO)
        Transaccion ingreso = new Transaccion(0, "Transferencia recibida de: " + origen.getNombre() + detalle,
                req.monto(), "INGRESO", "Transferencia", fecha);
        transaccionRepository.save(ingreso);

        return new OperacionResultadoDTO(true,
                "Transferencia de " + req.monto() + " " + origen.getMoneda() + " realizada exitosamente.",
                null);
    }

    // =========================================================================
    // PROCESO DE NEGOCIO 2: Compra / Venta de Divisas (PEN ⇄ USD)
    // =========================================================================
    @Transactional
    public OperacionResultadoDTO cambiarDivisa(CambioDivisaDTO req) {
        if (req.cuentaOrigenId() == null || req.cuentaDestinoId() == null) {
            throw new IllegalArgumentException("Debe especificar la cuenta de origen y de destino.");
        }
        if (req.cuentaOrigenId().equals(req.cuentaDestinoId())) {
            throw new IllegalArgumentException("La cuenta de origen y destino no pueden ser la misma.");
        }
        if (req.montoOrigen() == null || req.montoOrigen() <= 0) {
            throw new IllegalArgumentException("El monto a cambiar debe ser mayor a 0.");
        }
        if (req.tasaCambio() == null || req.tasaCambio() <= 0) {
            throw new IllegalArgumentException("La tasa de cambio debe ser positiva.");
        }

        Cuenta origen = cuentaRepository.findById(req.cuentaOrigenId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de origen no encontrada."));
        Cuenta destino = cuentaRepository.findById(req.cuentaDestinoId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de destino no encontrada."));

        if (origen.getMoneda().equalsIgnoreCase(destino.getMoneda())) {
            throw new IllegalArgumentException("Para transferir entre cuentas de la misma moneda use 'Transferencias'. El cambio de divisa requiere monedas diferentes.");
        }

        if (origen.getSaldo() < req.montoOrigen()) {
            throw new IllegalStateException("Saldo insuficiente en la cuenta '" + origen.getNombre()
                    + "'. Saldo disponible: " + origen.getSaldo() + " " + origen.getMoneda());
        }

        double montoDestino;
        if (origen.getMoneda().equalsIgnoreCase("PEN") && destino.getMoneda().equalsIgnoreCase("USD")) {
            // Compra de USD entregando PEN: USD = PEN / TipoCambio
            montoDestino = Math.round((req.montoOrigen() / req.tasaCambio()) * 100.0) / 100.0;
        } else if (origen.getMoneda().equalsIgnoreCase("USD") && destino.getMoneda().equalsIgnoreCase("PEN")) {
            // Venta de USD recibiendo PEN: PEN = USD * TipoCambio
            montoDestino = Math.round((req.montoOrigen() * req.tasaCambio()) * 100.0) / 100.0;
        } else {
            // Conversión genérica multiplicación
            montoDestino = Math.round((req.montoOrigen() * req.tasaCambio()) * 100.0) / 100.0;
        }

        origen.setSaldo(Math.round((origen.getSaldo() - req.montoOrigen()) * 100.0) / 100.0);
        destino.setSaldo(Math.round((destino.getSaldo() + montoDestino) * 100.0) / 100.0);
        cuentaRepository.save(origen);
        cuentaRepository.save(destino);

        String fecha = LocalDate.now().toString();
        String detalle = (req.concepto() != null && !req.concepto().isBlank()) ? " [" + req.concepto().trim() + "]" : "";

        transaccionRepository.save(new Transaccion(0,
                "Cambio Divisa debitado: -" + req.montoOrigen() + " " + origen.getMoneda() + " (T.C. " + req.tasaCambio() + ")" + detalle,
                req.montoOrigen(), "GASTO", "Cambio de Divisas", fecha));

        transaccionRepository.save(new Transaccion(0,
                "Cambio Divisa acreditado: +" + montoDestino + " " + destino.getMoneda() + " (T.C. " + req.tasaCambio() + ")" + detalle,
                montoDestino, "INGRESO", "Cambio de Divisas", fecha));

        return new OperacionResultadoDTO(true,
                "Cambio de divisa completado: Se debitaron " + req.montoOrigen() + " " + origen.getMoneda()
                        + " y se acreditaron " + montoDestino + " " + destino.getMoneda() + " (T.C. " + req.tasaCambio() + ").",
                null);
    }

    // =========================================================================
    // PROCESO DE NEGOCIO 3: Simulador, Desembolso de Préstamo y Pago de Cuotas
    // =========================================================================
    public SimulacionPrestamoDTO simularPrestamo(double monto, double tasaAnual, int meses) {
        if (monto <= 0) throw new IllegalArgumentException("El monto debe ser mayor a 0.");
        if (tasaAnual <= 0) throw new IllegalArgumentException("La tasa anual debe ser mayor a 0.");
        if (meses <= 0) throw new IllegalArgumentException("El plazo debe ser al menos de 1 mes.");

        double r = (tasaAnual / 100.0) / 12.0;
        double cuota;
        if (r > 0) {
            cuota = (monto * r * Math.pow(1 + r, meses)) / (Math.pow(1 + r, meses) - 1);
        } else {
            cuota = monto / meses;
        }
        cuota = Math.round(cuota * 100.0) / 100.0;

        List<SimulacionPrestamoDTO.CuotaSimuladaDTO> cronograma = new ArrayList<>();
        double saldo = monto;
        double totalIntereses = 0.0;

        for (int i = 1; i <= meses; i++) {
            double interesMes = Math.round((saldo * r) * 100.0) / 100.0;
            double capitalMes = Math.round((cuota - interesMes) * 100.0) / 100.0;
            if (i == meses) {
                capitalMes = saldo;
                cuota = capitalMes + interesMes;
            }
            saldo = Math.max(0.0, Math.round((saldo - capitalMes) * 100.0) / 100.0);
            totalIntereses += interesMes;

            String fechaVenc = LocalDate.now().plusMonths(i).toString();
            cronograma.add(new SimulacionPrestamoDTO.CuotaSimuladaDTO(
                    i, cuota, capitalMes, interesMes, saldo, fechaVenc));
        }

        totalIntereses = Math.round(totalIntereses * 100.0) / 100.0;
        double totalPagar = Math.round((monto + totalIntereses) * 100.0) / 100.0;

        return new SimulacionPrestamoDTO(monto, tasaAnual, meses, cuota, totalIntereses, totalPagar, cronograma);
    }

    @Transactional
    public OperacionResultadoDTO solicitarPrestamo(SolicitudPrestamoDTO req) {
        if (req.cuentaDestinoId() == null) throw new IllegalArgumentException("Debe seleccionar la cuenta para desembolso.");
        Cuenta cuentaDestino = cuentaRepository.findById(req.cuentaDestinoId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de desembolso no encontrada."));

        SimulacionPrestamoDTO sim = simularPrestamo(req.monto(), req.tasaInteresAnual(), req.plazoMeses());

        String fecha = LocalDate.now().toString();
        Prestamo prestamo = new Prestamo(
                sim.montoPrestado(),
                sim.tasaInteresAnual(),
                sim.plazoMeses(),
                sim.cuotaMensual(),
                sim.totalPagar(),
                sim.totalPagar(),
                "ACTIVO",
                fecha,
                cuentaDestino.getId()
        );

        for (SimulacionPrestamoDTO.CuotaSimuladaDTO c : sim.cronograma()) {
            CuotaPrestamo cuota = new CuotaPrestamo(
                    c.numeroCuota(),
                    c.montoCuota(),
                    c.capital(),
                    c.interes(),
                    c.saldoRestante(),
                    c.fechaVencimiento(),
                    "PENDIENTE"
            );
            prestamo.agregarCuota(cuota);
        }

        Prestamo guardado = prestamoRepository.save(prestamo);

        // Desembolso automático en la cuenta seleccionada
        cuentaDestino.setSaldo(Math.round((cuentaDestino.getSaldo() + req.monto()) * 100.0) / 100.0);
        cuentaRepository.save(cuentaDestino);

        // Registrar transacción de ingreso por desembolso
        transaccionRepository.save(new Transaccion(0,
                "Desembolso de Préstamo #" + guardado.getId() + " (" + req.plazoMeses() + " meses)",
                req.monto(), "INGRESO", "Préstamo", fecha));

        return new OperacionResultadoDTO(true,
                "¡Préstamo #" + guardado.getId() + " aprobado y desembolsado exitosamente! Se abonaron "
                        + req.monto() + " " + cuentaDestino.getMoneda() + " a la cuenta '" + cuentaDestino.getNombre() + "'.",
                guardado);
    }

    @Transactional
    public OperacionResultadoDTO pagarCuota(int cuotaId, PagoCuotaDTO req) {
        CuotaPrestamo cuota = cuotaRepository.findById(cuotaId)
                .orElseThrow(() -> new IllegalArgumentException("Cuota de préstamo no encontrada."));

        if ("PAGADA".equalsIgnoreCase(cuota.getEstado())) {
            throw new IllegalStateException("La cuota #" + cuota.getNumeroCuota() + " ya se encuentra pagada.");
        }

        if (req.cuentaDebitoId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una cuenta bancaria para efectuar el pago.");
        }

        Cuenta cuentaDebito = cuentaRepository.findById(req.cuentaDebitoId())
                .orElseThrow(() -> new IllegalArgumentException("Cuenta de débito no encontrada."));

        if (cuentaDebito.getSaldo() < cuota.getMontoCuota()) {
            throw new IllegalStateException("Saldo insuficiente en la cuenta '" + cuentaDebito.getNombre()
                    + "'. Se requieren " + cuota.getMontoCuota() + " pero dispone de " + cuentaDebito.getSaldo() + " " + cuentaDebito.getMoneda());
        }

        // 1. Debitar saldo
        cuentaDebito.setSaldo(Math.round((cuentaDebito.getSaldo() - cuota.getMontoCuota()) * 100.0) / 100.0);
        cuentaRepository.save(cuentaDebito);

        // 2. Marcar cuota como pagada
        String fecha = LocalDate.now().toString();
        cuota.setEstado("PAGADA");
        cuota.setFechaPago(fecha);
        cuotaRepository.save(cuota);

        // 3. Actualizar saldo pendiente del préstamo
        Prestamo prestamo = cuota.getPrestamo();
        double nuevoSaldoPendiente = Math.max(0.0, Math.round((prestamo.getSaldoPendiente() - cuota.getMontoCuota()) * 100.0) / 100.0);
        prestamo.setSaldoPendiente(nuevoSaldoPendiente);

        // 4. Si todas las cuotas están pagadas, cancelar préstamo
        List<CuotaPrestamo> todasCuotas = cuotaRepository.findByPrestamoIdOrderByNumeroCuotaAsc(prestamo.getId());
        boolean todasPagadas = todasCuotas.stream().allMatch(c -> "PAGADA".equalsIgnoreCase(c.getEstado()));
        if (todasPagadas) {
            prestamo.setEstado("CANCELADO");
        }
        prestamoRepository.save(prestamo);

        // 5. Registrar movimiento de transacción
        transaccionRepository.save(new Transaccion(0,
                "Pago de Cuota " + cuota.getNumeroCuota() + " de Préstamo #" + prestamo.getId(),
                cuota.getMontoCuota(), "GASTO", "Préstamo", fecha));

        return new OperacionResultadoDTO(true,
                "Cuota #" + cuota.getNumeroCuota() + " pagada con éxito con débito a la cuenta '" + cuentaDebito.getNombre() + "'.",
                cuota);
    }

    public List<Prestamo> listarPrestamos() {
        return prestamoRepository.findByOrderByFechaSolicitudDesc();
    }

    public Prestamo obtenerPrestamoPorId(int id) {
        return prestamoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Préstamo no encontrado."));
    }
}
