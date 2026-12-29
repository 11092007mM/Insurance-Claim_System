import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL, ClaimDocument } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ClaimDocumentService {
  private http = inject(HttpClient);
  private url = `${API_URL}/claim-documents`;

  getAll(claimId?: number): Observable<ClaimDocument[]> {
    let params = new HttpParams();
    if (claimId) params = params.set('claimId', claimId);
    return this.http.get<ClaimDocument[]>(this.url, { params });
  }
  getPending(): Observable<ClaimDocument[]> { return this.http.get<ClaimDocument[]>(`${this.url}/pending`); }
  getById(id: number): Observable<ClaimDocument> { return this.http.get<ClaimDocument>(`${this.url}/${id}`); }
  create(d: ClaimDocument): Observable<ClaimDocument> { return this.http.post<ClaimDocument>(this.url, d); }
  update(id: number, d: ClaimDocument): Observable<ClaimDocument> { return this.http.put<ClaimDocument>(`${this.url}/${id}`, d); }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}