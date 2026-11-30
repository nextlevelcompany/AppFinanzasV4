import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  TransferenciaRequest,
  CambioDivisaRequest,
  SolicitudPrestamoRequest,
  PagoCuotaRequest,
  SimulacionPrestamoResponse,
  Prestamo,
  OperacionResultado
} from '../models/operaciones.model';

@Injectable({
  providedIn: 'root'
})
export class OperacionesService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl + '/api/operaciones';

  // 1. Transferencias
  transferir(req: TransferenciaRequest): Observable<OperacionResultado> {
    return this.http.post<OperacionResultado>(`${this.baseUrl}/transferir`, req);
  }

  // 2. Cambio de Divisas
  cambiarDivisas(req: CambioDivisaRequest): Observable<OperacionResultado> {
    return this.http.post<OperacionResultado>(`${this.baseUrl}/divisas`, req);
  }

  // 3. Préstamos
  simularPrestamo(monto: number, tasa: number, plazo: number): Observable<SimulacionPrestamoResponse> {
    return this.http.get<SimulacionPrestamoResponse>(
      `${this.baseUrl}/prestamos/simular?monto=${monto}&tasa=${tasa}&plazo=${plazo}`
    );
  }

  solicitarPrestamo(req: SolicitudPrestamoRequest): Observable<OperacionResultado> {
    return this.http.post<OperacionResultado>(`${this.baseUrl}/prestamos/solicitar`, req);
  }

  listarPrestamos(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${this.baseUrl}/prestamos`);
  }

  obtenerPrestamo(id: number): Observable<Prestamo> {
    return this.http.get<Prestamo>(`${this.baseUrl}/prestamos/${id}`);
  }

  pagarCuota(cuotaId: number, req: PagoCuotaDTO): Observable<OperacionResultado> {
    return this.http.post<OperacionResultado>(`${this.baseUrl}/prestamos/cuotas/${cuotaId}/pagar`, req);
  }
}

export interface PagoCuotaDTO {
  cuentaDebitoId: number;
}
