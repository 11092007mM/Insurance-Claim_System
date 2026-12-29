import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL, InsuranceProduct } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private http = inject(HttpClient);
  private url = `${API_URL}/products`;

  getAll(): Observable<InsuranceProduct[]> { return this.http.get<InsuranceProduct[]>(this.url); }
  getById(id: number): Observable<InsuranceProduct> { return this.http.get<InsuranceProduct>(`${this.url}/${id}`); }
  create(p: InsuranceProduct): Observable<InsuranceProduct> { return this.http.post<InsuranceProduct>(this.url, p); }
  update(id: number, p: InsuranceProduct): Observable<InsuranceProduct> { return this.http.put<InsuranceProduct>(`${this.url}/${id}`, p); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}