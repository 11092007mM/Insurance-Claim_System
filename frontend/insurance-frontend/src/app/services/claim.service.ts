import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL, Claim } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ClaimService {
  private http = inject(HttpClient);
  private url = `${API_URL}/claims`;

  getAll(status?: string): Observable<Claim[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    return this.http.get<Claim[]>(this.url, { params });
  }
  getById(id: number): Observable<Claim> { return this.http.get<Claim>(`${this.url}/${id}`); }
  create(c: Claim): Observable<Claim> { return this.http.post<Claim>(this.url, c); }
  update(id: number, c: Claim): Observable<Claim> { return this.http.put<Claim>(`${this.url}/${id}`, c); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}