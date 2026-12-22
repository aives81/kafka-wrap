import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_CONFIG } from '../../core/config/api.config';
import {
  ConsumeMessagesQuery,
  ConsumeMessagesQuerySchema,
  ConsumeResponseSchema,
  ProduceMessageRequest,
  ProduceMessageRequestSchema,
  ProduceResponseSchema,
} from './messages.model';

@Injectable({ providedIn: 'root' })
export class MessagesService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_CONFIG.baseUrl}/messages`;

  produce(payload: ProduceMessageRequest): Observable<ReturnType<typeof ProduceResponseSchema.parse>> {
    const validated = ProduceMessageRequestSchema.parse(payload);
    return this.http
      .post<unknown>(`${this.baseUrl}/produce`, validated)
      .pipe(map((res) => ProduceResponseSchema.parse(res)));
  }

  consume(query: ConsumeMessagesQuery): Observable<ReturnType<typeof ConsumeResponseSchema.parse>> {
    const validated = ConsumeMessagesQuerySchema.parse(query);
    const params = new HttpParams()
      .set('topic', validated.topic)
      .set('fromBeginning', String(validated.fromBeginning))
      .set('maxMessages', String(validated.maxMessages));

    return this.http
      .get<unknown>(`${this.baseUrl}/consume`, { params })
      .pipe(map((res) => ConsumeResponseSchema.parse(res)));
  }
}
