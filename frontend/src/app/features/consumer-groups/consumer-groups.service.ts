import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_CONFIG } from '../../core/config/api.config';
import {
  ConsumerGroupDeleteResponseSchema,
  ConsumerGroupDetailResponseSchema,
  ConsumerGroupListResponseSchema,
} from './consumer-groups.model';

@Injectable({ providedIn: 'root' })
export class ConsumerGroupsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_CONFIG.baseUrl}/consumer-groups`;

  listGroups(): Observable<ReturnType<typeof ConsumerGroupListResponseSchema.parse>> {
    return this.http
      .get<unknown>(this.baseUrl)
      .pipe(map((res) => ConsumerGroupListResponseSchema.parse(res)));
  }

  describeGroup(
    groupId: string
  ): Observable<ReturnType<typeof ConsumerGroupDetailResponseSchema.parse>> {
    return this.http
      .get<unknown>(`${this.baseUrl}/${encodeURIComponent(groupId)}`)
      .pipe(map((res) => ConsumerGroupDetailResponseSchema.parse(res)));
  }

  deleteGroup(
    groupId: string
  ): Observable<ReturnType<typeof ConsumerGroupDeleteResponseSchema.parse>> {
    return this.http
      .delete<unknown>(`${this.baseUrl}/${encodeURIComponent(groupId)}`)
      .pipe(map((res) => ConsumerGroupDeleteResponseSchema.parse(res)));
  }
}
