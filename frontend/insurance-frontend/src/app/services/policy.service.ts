import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL, Policy } from '../models/models';

@Injectable({ providedIn: 'root' })
export class PolicyService {
  private http = inject(HttpClient);
  private url = `${API_URL}/policies`;

  getAll(): Observable<Policy[]> { return this.http.get<Policy[]>(this.url); }
  getById(id: number): Observable<Policy> { return this.http.get<Policy>(`${this.url}/${id}`); }
  getExpiring(days = 30): Observable<Policy[]> {
    return this.http.get<Policy[]>(`${this.url}/expiring`, { params: new HttpParams().set('days', days) });
  }
  create(p: Policy): Observable<Policy> { return this.http.post<Policy>(this.url, p); }
  update(id: number, p: Policy): Observable<Policy> { return this.http.put<Policy>(`${this.url}/${id}`, p); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}