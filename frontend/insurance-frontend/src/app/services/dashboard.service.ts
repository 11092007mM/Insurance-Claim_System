import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL, DashboardResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);
  get(): Observable<DashboardResponse> { return this.http.get<DashboardResponse>(`${API_URL}/dashboard`); }
}