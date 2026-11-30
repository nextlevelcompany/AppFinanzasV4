package com.jc.appfinanzas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jc.appfinanzas.dto.CambioDivisaDTO;
import com.jc.appfinanzas.dto.OperacionResultadoDTO;
import com.jc.appfinanzas.dto.PagoCuotaDTO;
import com.jc.appfinanzas.dto.SimulacionPrestamoDTO;
import com.jc.appfinanzas.dto.SolicitudPrestamoDTO;
import com.jc.appfinanzas.dto.TransferenciaDTO;
import com.jc.appfinanzas.entity.Prestamo;
import com.jc.appfinanzas.service.OperacionesFinancierasService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/operaciones")
public class OperacionesFinancierasController {

    private final OperacionesFinancierasService operacionesService;

    public OperacionesFinancierasController(OperacionesFinancierasService operacionesService) {
        this.operacionesService = operacionesService;
    }

    // ==========================================
    // PROCESO 1: TRANSFERENCIA DE FONDOS
    // ==========================================
    @PostMapping("/transferir")
    public ResponseEntity<OperacionResultadoDTO> transferir(@RequestBody TransferenciaDTO req) {
        try {
            OperacionResultadoDTO res = operacionesService.transferir(req);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(new OperacionResultadoDTO(false, ex.getMessage(), null));
        }
    }

    // ==========================================
    // PROCESO 2: CAMBIO DE DIVISAS
    // ==========================================
    @PostMapping("/divisas")
    public ResponseEntity<OperacionResultadoDTO> cambiarDivisas(@RequestBody CambioDivisaDTO req) {
        try {
            OperacionResultadoDTO res = operacionesService.cambiarDivisa(req);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(new OperacionResultadoDTO(false, ex.getMessage(), null));
        }
    }

    // ==========================================
    // PROCESO 3: PRÉSTAMOS FINANCIEROS
    // ==========================================
    @GetMapping("/prestamos/simular")
    public ResponseEntity<?> simularPrestamo(@RequestParam double monto,
                                             @RequestParam double tasa,
                                             @RequestParam int plazo) {
        try {
            SimulacionPrestamoDTO sim = operacionesService.simularPrestamo(monto, tasa, plazo);
            return ResponseEntity.ok(sim);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new OperacionResultadoDTO(false, ex.getMessage(), null));
        }
    }

    @PostMapping("/prestamos/solicitar")
    public ResponseEntity<OperacionResultadoDTO> solicitarPrestamo(@RequestBody SolicitudPrestamoDTO req) {
        try {
            OperacionResultadoDTO res = operacionesService.solicitarPrestamo(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(res);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(new OperacionResultadoDTO(false, ex.getMessage(), null));
        }
    }

    @GetMapping("/prestamos")
    public List<Prestamo> listarPrestamos() {
        return operacionesService.listarPrestamos();
    }

    @GetMapping("/prestamos/{id}")
    public ResponseEntity<?> obtenerPrestamo(@PathVariable int id) {
        try {
            return ResponseEntity.ok(operacionesService.obtenerPrestamoPorId(id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/prestamos/cuotas/{cuotaId}/pagar")
    public ResponseEntity<OperacionResultadoDTO> pagarCuota(@PathVariable int cuotaId, @RequestBody PagoCuotaDTO req) {
        try {
            OperacionResultadoDTO res = operacionesService.pagarCuota(cuotaId, req);
            return ResponseEntity.ok(res);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(new OperacionResultadoDTO(false, ex.getMessage(), null));
        }
    }
}
