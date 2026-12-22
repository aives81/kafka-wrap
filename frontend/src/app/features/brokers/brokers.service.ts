import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_CONFIG } from '../../core/config/api.config';
import { BrokerListResponseSchema, QuorumResponseSchema } from './brokers.model';

@Injectable({ providedIn: 'root' })
export class BrokersService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_CONFIG.baseUrl}/brokers`;

  listBrokers(): Observable<ReturnType<typeof BrokerListResponseSchema.parse>> {
    return this.http
      .get<unknown>(this.baseUrl)
      .pipe(map((res) => BrokerListResponseSchema.parse(res)));
  }

  describeQuorum(): Observable<ReturnType<typeof QuorumResponseSchema.parse>> {
    return this.http
      .get<unknown>(`${this.baseUrl}/quorum`)
      .pipe(map((res) => QuorumResponseSchema.parse(res)));
  }
}
