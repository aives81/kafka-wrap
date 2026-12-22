import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_CONFIG } from '../../core/config/api.config';
import {
  LoginApiResponse,
  LoginApiResponseSchema,
  LoginRequest,
  LoginRequestSchema,
} from './auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  login(payload: LoginRequest): Observable<LoginApiResponse> {
    const validated = LoginRequestSchema.parse(payload);
    return this.http
      .post<unknown>(`${API_CONFIG.baseUrl}/auth/login`, validated)
      .pipe(map((res) => LoginApiResponseSchema.parse(res)));
  }

  logout(): Observable<unknown> {
    return this.http.post(`${API_CONFIG.baseUrl}/auth/logout`, {});
  }
}
