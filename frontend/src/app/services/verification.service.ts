import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_ENDPOINTS } from '../config/app.constants';
import {
  ReferentielsResponse,
  ResultatResponse,
  VerificationRequest,
} from '../models/verification.models';

@Injectable({
  providedIn: 'root',
})
export class VerificationService {
  private readonly http = inject(HttpClient);

  getReferentiels(): Observable<ReferentielsResponse> {
    return this.http.get<ReferentielsResponse>(API_ENDPOINTS.referentiels);
  }

  verifierCoupon(request: VerificationRequest): Observable<ResultatResponse> {
    return this.http.post<ResultatResponse>(API_ENDPOINTS.verifications, request);
  }

  getStatutVerification(demandeId: number): Observable<ResultatResponse> {
    return this.http.get<ResultatResponse>(`${API_ENDPOINTS.verifications}/${demandeId}`);
  }
}
