import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Buyer } from '../models/buyer.model';
import { Page } from '../models/page.model';

@Injectable({
  providedIn: 'root',
})
export class BuyerService {
  private apiUrl = '/api/buyers';

  constructor(private http: HttpClient) {}

  public getList(filters?: {
    name?: string;
    page?: number;
    size?: number;
  }): Observable<Page<Buyer>> {
    let params = new HttpParams();
    if (filters?.name) params = params.append('name', filters.name);
    if (filters?.page) params = params.append('page', filters.page);
    if (filters?.size) params = params.append('size', filters.size);

    return this.http.get<Page<Buyer>>(this.apiUrl, { params });
  }

  public createBuyer(buyer: { name: string }): Observable<Buyer> {
    return this.http.post<Buyer>(this.apiUrl, buyer);
  }
}
