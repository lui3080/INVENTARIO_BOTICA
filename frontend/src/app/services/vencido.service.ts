import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ActualizarVencidoRequest,
  BajaVencidoRequest,
  MedicamentoVencido
} from '../models/vencido';
import { Pagina } from '../models/pagina';

@Injectable({ providedIn: 'root' })
export class VencidoService {
  private http = inject(HttpClient);
  private apiUrl = '/api/vencidos';

  listarPaginado(
    page: number,
    size: number,
    sort: string = 'fechaBaja,desc'
  ): Observable<Pagina<MedicamentoVencido>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<Pagina<MedicamentoVencido>>(this.apiUrl, { params });
  }

  buscarPorNombre(
    nombre: string,
    page: number,
    size: number,
    sort: string = 'fechaBaja,desc'
  ): Observable<Pagina<MedicamentoVencido>> {
    const params = new HttpParams()
      .set('nombre', nombre)
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<Pagina<MedicamentoVencido>>(`${this.apiUrl}/buscar`, { params });
  }

  registrarBaja(request: BajaVencidoRequest): Observable<MedicamentoVencido> {
    return this.http.post<MedicamentoVencido>(this.apiUrl, request);
  }

  actualizar(id: number, request: ActualizarVencidoRequest): Observable<MedicamentoVencido> {
    return this.http.put<MedicamentoVencido>(`${this.apiUrl}/${id}`, request);
  }

  anular(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  reporte(
    fechaInicio: string,
    fechaFin: string,
    nombre: string,
    page: number,
    size: number
  ): Observable<Pagina<MedicamentoVencido>> {
    let params = new HttpParams()
      .set('nombre', nombre)
      .set('page', page)
      .set('size', size)
      .set('sort', 'fechaBaja,desc');

    if (fechaInicio) {
      params = params.set('fechaInicio', fechaInicio);
    }
    if (fechaFin) {
      params = params.set('fechaFin', fechaFin);
    }

    return this.http.get<Pagina<MedicamentoVencido>>(`${this.apiUrl}/reporte`, { params });
  }
}
