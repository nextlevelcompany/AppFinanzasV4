import { Component, inject, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CuentaService } from '../../services/cuenta.service';
import { OperacionesService } from '../../services/operaciones.service';
import { Cuenta } from '../../models/cuenta.model';

@Component({
  selector: 'app-divisas',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './divisas.html',
  styleUrl: './divisas.css'
})
export class DivisasComponent implements OnInit {
  private readonly cuentaService = inject(CuentaService);
  private readonly operacionesService = inject(OperacionesService);
  private readonly cdr = inject(ChangeDetectorRef);

  cuentas: Cuenta[] = [];
  isLoading = false;
  isEnviando = false;
  successMessage = '';
  errorMessage = '';

  // Modo: 'COMPRAR_USD' (Entrego PEN, Recibo USD) o 'VENDER_USD' (Entrego USD, Recibo PEN)
  modo: 'COMPRAR_USD' | 'VENDER_USD' = 'COMPRAR_USD';

  tasaCompra = 3.75;
  tasaVenta = 3.78;

  cuentaSolesId = 0;
  cuentaDolaresId = 0;
  montoOrigen = 0;
  concepto = '';

  ngOnInit(): void {
    this.cargarCuentas();
  }

  cargarCuentas(): void {
    this.isLoading = true;
    this.cuentaService.listar().subscribe({
      next: (data) => {
        this.cuentas = data;
        const cSoles = this.cuentasSoles;
        const cUsd = this.cuentasDolares;
        if (cSoles.length > 0 && !this.cuentaSolesId) this.cuentaSolesId = cSoles[0].id || 0;
        if (cUsd.length > 0 && !this.cuentaDolaresId) this.cuentaDolaresId = cUsd[0].id || 0;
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

  get cuentasSoles(): Cuenta[] {
    return this.cuentas.filter(c => c.moneda === 'PEN');
  }

  get cuentasDolares(): Cuenta[] {
    return this.cuentas.filter(c => c.moneda === 'USD');
  }

  get cuentaSolesSeleccionada(): Cuenta | undefined {
    return this.cuentas.find(c => c.id === Number(this.cuentaSolesId));
  }

  get cuentaDolaresSeleccionada(): Cuenta | undefined {
    return this.cuentas.find(c => c.id === Number(this.cuentaDolaresId));
  }

  get tasaAplicada(): number {
    return this.modo === 'COMPRAR_USD' ? this.tasaVenta : this.tasaCompra;
  }

  get montoDestinoCalculado(): number {
    if (!this.montoOrigen || this.montoOrigen <= 0 || !this.tasaAplicada) return 0;
    if (this.modo === 'COMPRAR_USD') {
      // Entrego PEN, recibo USD = PEN / tasa
      return Math.round((this.montoOrigen / this.tasaAplicada) * 100) / 100;
    } else {
      // Entrego USD, recibo PEN = USD * tasa
      return Math.round((this.montoOrigen * this.tasaAplicada) * 100) / 100;
    }
  }

  get cuentaOrigenActual(): Cuenta | undefined {
    return this.modo === 'COMPRAR_USD' ? this.cuentaSolesSeleccionada : this.cuentaDolaresSeleccionada;
  }

  get cuentaDestinoActual(): Cuenta | undefined {
    return this.modo === 'COMPRAR_USD' ? this.cuentaDolaresSeleccionada : this.cuentaSolesSeleccionada;
  }

  cambiarModo(nuevoModo: 'COMPRAR_USD' | 'VENDER_USD'): void {
    this.modo = nuevoModo;
    this.montoOrigen = 0;
    this.errorMessage = '';
    this.successMessage = '';
  }

  onSubmit(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const origen = this.cuentaOrigenActual;
    const destino = this.cuentaDestinoActual;

    if (!origen || !destino) {
      this.errorMessage = 'Debe seleccionar una cuenta en Soles y una cuenta en Dólares.';
      return;
    }

    if (!this.montoOrigen || this.montoOrigen <= 0) {
      this.errorMessage = 'Ingrese un monto válido para la operación de cambio.';
      return;
    }

    if (this.montoOrigen > origen.saldo) {
      this.errorMessage = `Saldo insuficiente en la cuenta '${origen.nombre}'. Saldo disponible: ${origen.saldo} ${origen.moneda}.`;
      return;
    }

    this.isEnviando = true;
    this.operacionesService.cambiarDivisas({
      cuentaOrigenId: origen.id || 0,
      cuentaDestinoId: destino.id || 0,
      montoOrigen: Number(this.montoOrigen),
      tasaCambio: this.tasaAplicada,
      concepto: this.concepto?.trim()
    }).subscribe({
      next: (res) => {
        this.isEnviando = false;
        this.successMessage = res.mensaje;
        this.montoOrigen = 0;
        this.concepto = '';
        this.cargarCuentas();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isEnviando = false;
        this.errorMessage = err.error?.mensaje || err.message || 'Error al procesar el cambio de divisas.';
        this.cdr.detectChanges();
      }
    });
  }
}
