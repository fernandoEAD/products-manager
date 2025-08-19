import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Order } from '../models/order.model';
import { Page } from '../models/page.model';

@Injectable({
  providedIn: 'root',
})
export class OrderService {
  private apiUrl = '/api/orders';

  constructor(private http: HttpClient) {}

  public getOrders(
    filters: {
      page?: number;
      size?: number;
      sort?: string;
      sortDirection?: string;
      search?: string;
    } = {}
  ): Observable<Page<Order>> {
    let params = new HttpParams();
    if (filters.search) params = params.append('search', filters.search);
    if (filters.page !== undefined)
      params = params.append('page', filters.page.toString());
    if (filters.size !== undefined)
      params = params.append('size', filters.size.toString());
    if (filters.sort) {
      let sortParam = filters.sort;
      if (filters.sortDirection) sortParam += `,${filters.sortDirection}`;

      params = params.append('sort', sortParam);
    }

    return this.http.get<Page<Order>>(this.apiUrl, { params });
  }
  public create(
    order: Omit<
      Order,
      'id' | 'totalProducts' | 'createdAt' | 'updatedAt' | 'deletedAt'
    >
  ): Observable<Order> {
    return this.http.post<Order>(this.apiUrl, order);
  }

  public update(
    id: number,
    order: Omit<
      Order,
      'id' | 'totalProducts' | 'createdAt' | 'updatedAt' | 'deletedAt'
    >
  ): Observable<Order> {
    return this.http.put<Order>(`${this.apiUrl}/${id}`, order);
  }

  public toggleOrderStatus(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${id}/toggle-status`, {});
  }

  public getById(id: number): Observable<Order> {
    return this.http.get<Order>(`${this.apiUrl}/${id}`);
  }
}
