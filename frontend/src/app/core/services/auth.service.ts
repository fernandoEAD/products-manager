import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private apiUrl = '/api/auth';

  constructor(private http: HttpClient) {}

  public login(credentials: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, credentials).pipe(
      tap((response: any) => {
        localStorage.setItem('token', response.token);
      })
    );
  }

  public register(user: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, user);
  }

  public getToken(): string | null {
    return localStorage.getItem('token');
  }
  public isLoggedIn(): boolean {
    return !!this.getToken();
  }

  public logout(): void {
    localStorage.removeItem('token');
  }

  public me(): Observable<any> {
    return this.http.get('/api/users/me');
  }
}
