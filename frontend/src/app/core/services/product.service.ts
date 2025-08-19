import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../models/page.model';
import { Product } from '../models/product.model';

@Injectable({
  providedIn: 'root',
})
export class ProductService {
  private apiUrl = '/api/products';
  private http: HttpClient = inject(HttpClient);

  public getList(
    filters: {
      name?: string;
      active?: boolean;
      sort?: string;
      sortDirection?: string;
      page?: number;
      size?: number;
    } = {}
  ): Observable<Page<Product>> {
    let params = new HttpParams();
    if (filters.name) params = params.append('name', filters.name);
    if (typeof filters.active === 'boolean')
      params = params.append('active', filters.active);
    if (filters.sort) {
      let sortParam = filters.sort;
      if (filters.sortDirection) sortParam += `,${filters.sortDirection}`;

      params = params.append('sort', sortParam);
    }
    if (filters.page) params = params.append('page', filters.page);
    if (filters.size) params = params.append('size', filters.size);

    return this.http.get<Page<Product>>(this.apiUrl, { params });
  }

  public getById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.apiUrl}/${id}`);
  }

  public create(
    product: Omit<Product, 'id' | 'createdAt' | 'updatedAt' | 'deletedAt'>
  ): Observable<Product> {
    return this.http.post<Product>(this.apiUrl, product);
  }

  public update(
    id: number,
    product: Partial<
      Omit<Product, 'id' | 'createdAt' | 'updatedAt' | 'deletedAt'>
    >
  ): Observable<Product> {
    return this.http.put<Product>(`${this.apiUrl}/${id}`, product);
  }

  public toggleStatus(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${id}/toggle-status`, {});
  }
}
