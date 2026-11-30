import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CuentaService } from '../../services/cuenta.service';
import { OperacionesService } from '../../services/operaciones.service';
import { Cuenta } from '../../models/cuenta.model';
import { TransferenciaRequest } from '../../models/operaciones.model';

@Component({
  selector: 'app-transferencias',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transferencias.html',
  styleUrl: './transferencias.css'
})
export class TransferenciasComponent implements OnInit {
  private readonly cuentaService = inject(CuentaService);
  private readonly operacionesService = inject(OperacionesService);
  private readonly cdr = inject(ChangeDetectorRef);

  cuentas: Cuenta[] = [];
  isLoading = false;
  isEnviando = false;
  successMessage = '';
  errorMessage = '';

  datos: TransferenciaRequest = {
    cuentaOrigenId: 0,
    cuentaDestinoId: 0,
    monto: 0,
    concepto: ''
  };

  ngOnInit(): void {
    this.cargarCuentas();
  }

  cargarCuentas(): void {
    this.isLoading = true;
    this.cuentaService.listar().subscribe({
      next: (data) => {
        this.cuentas = data;
        if (this.cuentas.length >= 2 && !this.datos.cuentaOrigenId) {
          this.datos.cuentaOrigenId = this.cuentas[0].id || 0;
          const destino = this.cuentas.find(c => c.id !== this.datos.cuentaOrigenId && c.moneda === this.cuentas[0].moneda);
          if (destino) this.datos.cuentaDestinoId = destino.id || 0;
        }
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = 'Error al cargar cuentas: ' + (err.error || err.message);
        this.isLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get cuentaOrigenSeleccionada(): Cuenta | undefined {
    return this.cuentas.find(c => c.id === Number(this.datos.cuentaOrigenId));
  }

  get cuentaDestinoSeleccionada(): Cuenta | undefined {
    return this.cuentas.find(c => c.id === Number(this.datos.cuentaDestinoId));
  }

  get cuentasDestinoDisponibles(): Cuenta[] {
    const origen = this.cuentaOrigenSeleccionada;
    if (!origen) return [];
    return this.cuentas.filter(c => c.id !== origen.id && c.moneda === origen.moneda);
  }

  onOrigenChange(): void {
    const disponibles = this.cuentasDestinoDisponibles;
    if (!disponibles.some(c => c.id === Number(this.datos.cuentaDestinoId))) {
      this.datos.cuentaDestinoId = disponibles.length > 0 ? (disponibles[0].id || 0) : 0;
    }
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.datos.cuentaOrigenId || !this.datos.cuentaDestinoId) {
      this.errorMessage = 'Debe seleccionar tanto la cuenta de origen como la de destino.';
      return;
    }

    if (this.datos.cuentaOrigenId === this.datos.cuentaDestinoId) {
      this.errorMessage = 'La cuenta de origen y destino no pueden ser la misma.';
      return;
    }

    if (!this.datos.monto || this.datos.monto <= 0) {
      this.errorMessage = 'Ingrese un monto mayor a cero.';
      return;
    }

    const origen = this.cuentaOrigenSeleccionada;
    if (origen && this.datos.monto > origen.saldo) {
      this.errorMessage = `Saldo insuficiente. Dispone de ${origen.saldo} ${origen.moneda}.`;
      return;
    }

    this.isEnviando = true;
    this.operacionesService.transferir({
      cuentaOrigenId: Number(this.datos.cuentaOrigenId),
      cuentaDestinoId: Number(this.datos.cuentaDestinoId),
      monto: Number(this.datos.monto),
      concepto: this.datos.concepto?.trim()
    }).subscribe({
      next: (res) => {
        this.isEnviando = false;
        this.successMessage = res.mensaje;
        this.datos.monto = 0;
        this.datos.concepto = '';
        this.cargarCuentas();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isEnviando = false;
        this.errorMessage = err.error?.mensaje || err.message || 'Error al procesar la transferencia.';
        this.cdr.detectChanges();
      }
    });
  }
}
