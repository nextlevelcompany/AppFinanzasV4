export interface TransferenciaRequest {
  cuentaOrigenId: number;
  cuentaDestinoId: number;
  monto: number;
  concepto?: string;
}

export interface CambioDivisaRequest {
  cuentaOrigenId: number;
  cuentaDestinoId: number;
  montoOrigen: number;
  tasaCambio: number;
  concepto?: string;
}

export interface SolicitudPrestamoRequest {
  cuentaDestinoId: number;
  monto: number;
  tasaInteresAnual: number;
  plazoMeses: number;
}

export interface PagoCuotaRequest {
  cuentaDebitoId: number;
}

export interface CuotaSimulada {
  numeroCuota: number;
  montoCuota: number;
  capital: number;
  interes: number;
  saldoRestante: number;
  fechaVencimiento: string;
}

export interface SimulacionPrestamoResponse {
  montoPrestado: number;
  tasaInteresAnual: number;
  plazoMeses: number;
  cuotaMensual: number;
  totalIntereses: number;
  totalPagar: number;
  cronograma: CuotaSimulada[];
}

export interface CuotaPrestamo {
  id: number;
  numeroCuota: number;
  montoCuota: number;
  capital: number;
  interes: number;
  saldoRestante: number;
  fechaVencimiento: string;
  estado: 'PENDIENTE' | 'PAGADA';
  fechaPago?: string;
}

export interface Prestamo {
  id: number;
  montoPrestado: number;
  tasaInteresAnual: number;
  plazoMeses: number;
  cuotaMensual: number;
  totalPagar: number;
  saldoPendiente: number;
  estado: 'ACTIVO' | 'CANCELADO';
  fechaSolicitud: string;
  cuentaDestinoId: number;
  cuotas: CuotaPrestamo[];
}

export interface OperacionResultado {
  exito: boolean;
  mensaje: string;
  datos?: any;
}
