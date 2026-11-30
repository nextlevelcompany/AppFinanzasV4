import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CuentaService } from '../../services/cuenta.service';
import { OperacionesService } from '../../services/operaciones.service';
import { Cuenta } from '../../models/cuenta.model';
import { Prestamo, CuotaPrestamo, SimulacionPrestamoResponse } from '../../models/operaciones.model';

@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css'
})
export class PrestamosComponent implements OnInit {
  private readonly cuentaService = inject(CuentaService);
  private readonly operacionesService = inject(OperacionesService);
  private readonly cdr = inject(ChangeDetectorRef);

  tabActiva: 'SIMULADOR' | 'MIS_PRESTAMOS' = 'SIMULADOR';

  cuentas: Cuenta[] = [];
  prestamos: Prestamo[] = [];
  prestamoSeleccionado?: Prestamo;

  isLoading = false;
  isSimulando = false;
  isSolicitando = false;
  isPagando = false;

  successMessage = '';
  errorMessage = '';

  // Parámetros del Simulador
  monto = 2000;
  tasaAnual = 14.5;
  plazoMeses = 6;
  cuentaDesembolsoId = 0;

  simulacion?: SimulacionPrestamoResponse;

  // Estado para modal/pago de cuota
  cuotaParaPagar?: CuotaPrestamo;
  cuentaDebitoPagoId = 0;

  ngOnInit(): void {
    this.cargarCuentas();
    this.cargarPrestamos();
    this.ejecutarSimulacion();
  }

  cargarCuentas(): void {
    this.cuentaService.listar().subscribe({
      next: (data) => {
        this.cuentas = data;
        if (this.cuentas.length > 0 && !this.cuentaDesembolsoId) {
          this.cuentaDesembolsoId = this.cuentas[0].id || 0;
          this.cuentaDebitoPagoId = this.cuentas[0].id || 0;
        }
        this.cdr.detectChanges();
      }
    });
  }

  cargarPrestamos(): void {
    this.operacionesService.listarPrestamos().subscribe({
      next: (data) => {
        this.prestamos = data;
        if (this.prestamos.length > 0) {
          if (!this.prestamoSeleccionado) {
            this.prestamoSeleccionado = this.prestamos[0];
          } else {
            this.prestamoSeleccionado = this.prestamos.find(p => p.id === this.prestamoSeleccionado?.id) || this.prestamos[0];
          }
        }
        this.cdr.detectChanges();
      }
    });
  }

  ejecutarSimulacion(): void {
    if (this.monto <= 0 || this.tasaAnual <= 0 || this.plazoMeses <= 0) return;
    this.isSimulando = true;
    this.operacionesService.simularPrestamo(this.monto, this.tasaAnual, this.plazoMeses).subscribe({
      next: (res) => {
        this.simulacion = res;
        this.isSimulando = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isSimulando = false;
        this.cdr.detectChanges();
      }
    });
  }

  solicitarPrestamo(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.cuentaDesembolsoId) {
      this.errorMessage = 'Debe seleccionar una cuenta bancaria para recibir el desembolso.';
      return;
    }

    if (this.monto < 100) {
      this.errorMessage = 'El monto mínimo a solicitar es de S/ 100.00.';
      return;
    }

    this.isSolicitando = true;
    this.operacionesService.solicitarPrestamo({
      cuentaDestinoId: Number(this.cuentaDesembolsoId),
      monto: Number(this.monto),
      tasaInteresAnual: Number(this.tasaAnual),
      plazoMeses: Number(this.plazoMeses)
    }).subscribe({
      next: (res) => {
        this.isSolicitando = false;
        this.successMessage = res.mensaje;
        this.cargarCuentas();
        this.cargarPrestamos();
        this.tabActiva = 'MIS_PRESTAMOS';
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isSolicitando = false;
        this.errorMessage = err.error?.mensaje || err.message || 'Error al solicitar el préstamo.';
        this.cdr.detectChanges();
      }
    });
  }

  seleccionarPrestamo(p: Prestamo): void {
    this.prestamoSeleccionado = p;
  }

  abrirPagoCuota(cuota: CuotaPrestamo): void {
    this.cuotaParaPagar = cuota;
    if (this.cuentas.length > 0 && !this.cuentaDebitoPagoId) {
      this.cuentaDebitoPagoId = this.cuentas[0].id || 0;
    }
  }

  cancelarPagoCuota(): void {
    this.cuotaParaPagar = undefined;
  }

  confirmarPagoCuota(): void {
    if (!this.cuotaParaPagar || !this.cuentaDebitoPagoId) return;

    this.isPagando = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.operacionesService.pagarCuota(this.cuotaParaPagar.id, {
      cuentaDebitoId: Number(this.cuentaDebitoPagoId)
    }).subscribe({
      next: (res) => {
        this.isPagando = false;
        this.successMessage = res.mensaje;
        this.cuotaParaPagar = undefined;
        this.cargarCuentas();
        this.cargarPrestamos();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isPagando = false;
        this.errorMessage = err.error?.mensaje || err.message || 'Error al pagar la cuota.';
        this.cdr.detectChanges();
      }
    });
  }

  obtenerNombreCuenta(id: number): string {
    const c = this.cuentas.find(item => item.id === id);
    return c ? `${c.nombre} (${c.moneda})` : `Cuenta #${id}`;
  }

  calcularProgreso(p: Prestamo): number {
    if (!p.totalPagar || p.totalPagar <= 0) return 0;
    const pagado = p.totalPagar - p.saldoPendiente;
    return Math.min(100, Math.round((pagado / p.totalPagar) * 100));
  }
}
