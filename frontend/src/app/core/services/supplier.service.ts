import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../models/page.model';
import { Supplier } from '../models/supplier.model';

@Injectable({
  providedIn: 'root',
})
export class SupplierService {
  private apiUrl = '/api/suppliers';

  constructor(private http: HttpClient) {}

  public getList(filters?: {
    name?: string;
    page?: number;
    size?: number;
  }): Observable<Page<Supplier>> {
    let params = new HttpParams();
    if (filters?.name) params = params.append('name', filters.name);
    if (filters?.page) params = params.append('page', filters.page);
    if (filters?.size) params = params.append('size', filters.size);

    return this.http.get<Page<Supplier>>(this.apiUrl, { params });
  }

  public createSupplier(supplier: { name: string }): Observable<Supplier> {
    return this.http.post<Supplier>(this.apiUrl, supplier);
  }
}
