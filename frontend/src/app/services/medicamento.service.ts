import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Medicamento } from '../models/medicamento';
import { Pagina } from '../models/pagina';

export interface FiltrosMedicamento {
  nombre: string;
  precioMin: number;
  precioMax: number;
  stockMin: number;
}

@Injectable({ providedIn: 'root' })
export class MedicamentoService {
  private http = inject(HttpClient);
  private apiUrl = '/api/medicamentos';

  listarPaginado(page: number, size: number, sort: string = 'id,asc'): Observable<Pagina<Medicamento>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<Pagina<Medicamento>>(this.apiUrl, { params });
  }

  listarTodos(): Observable<Medicamento[]> {
    return this.http.get<Medicamento[]>(`${this.apiUrl}/lista`);
  }

  obtener(id: number): Observable<Medicamento> {
    return this.http.get<Medicamento>(`${this.apiUrl}/${id}`);
  }

  crear(medicamento: Partial<Medicamento>): Observable<Medicamento> {
    return this.http.post<Medicamento>(this.apiUrl, medicamento);
  }

  actualizar(id: number, medicamento: Partial<Medicamento>): Observable<Medicamento> {
    return this.http.put<Medicamento>(`${this.apiUrl}/${id}`, medicamento);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  buscarAvanzado(
    filtros: FiltrosMedicamento,
    page: number,
    size: number,
    sort: string = 'precio,asc'
  ): Observable<Pagina<Medicamento>> {
    const params = new HttpParams()
      .set('nombre', filtros.nombre)
      .set('precioMin', filtros.precioMin)
      .set('precioMax', filtros.precioMax)
      .set('stockMin', filtros.stockMin)
      .set('page', page)
      .set('size', size)
      .set('sort', sort);

    return this.http.get<Pagina<Medicamento>>(`${this.apiUrl}/pagina/avanzada`, { params });
  }

  listarVencidos(
    page: number,
    size: number,
    sort: string = 'fechaVencimiento,asc',
    nombre: string = ''
  ): Observable<Pagina<Medicamento>> {
    const params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort)
      .set('nombre', nombre);

    return this.http.get<Pagina<Medicamento>>(`${this.apiUrl}/vencidos`, { params });
  }
}
