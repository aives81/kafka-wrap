import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
import { API_CONFIG } from '../../core/config/api.config';
import {
  CreateTopicRequest,
  CreateTopicRequestSchema,
  TopicDetailResponseSchema,
  TopicListResponseSchema,
  TopicMutationResponseSchema,
  UpdatePartitionsRequestSchema,
} from './topics.model';

@Injectable({ providedIn: 'root' })
export class TopicsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${API_CONFIG.baseUrl}/topics`;

  listTopics(includeInternal: boolean): Observable<ReturnType<typeof TopicListResponseSchema.parse>> {
    const params = new HttpParams().set('includeInternal', String(includeInternal));
    return this.http
      .get<unknown>(this.baseUrl, { params })
      .pipe(map((res) => TopicListResponseSchema.parse(res)));
  }

  describeTopic(name: string): Observable<ReturnType<typeof TopicDetailResponseSchema.parse>> {
    return this.http
      .get<unknown>(`${this.baseUrl}/${encodeURIComponent(name)}`)
      .pipe(map((res) => TopicDetailResponseSchema.parse(res)));
  }

  createTopic(payload: CreateTopicRequest): Observable<ReturnType<typeof TopicDetailResponseSchema.parse>> {
    const validated = CreateTopicRequestSchema.parse(payload);
    return this.http
      .post<unknown>(this.baseUrl, validated)
      .pipe(map((res) => TopicDetailResponseSchema.parse(res)));
  }

  updatePartitions(
    name: string,
    partitions: number
  ): Observable<ReturnType<typeof TopicMutationResponseSchema.parse>> {
    const validated = UpdatePartitionsRequestSchema.parse({ partitions });
    return this.http
      .patch<unknown>(`${this.baseUrl}/${encodeURIComponent(name)}/partitions`, validated)
      .pipe(map((res) => TopicMutationResponseSchema.parse(res)));
  }

  deleteTopic(name: string): Observable<ReturnType<typeof TopicMutationResponseSchema.parse>> {
    return this.http
      .delete<unknown>(`${this.baseUrl}/${encodeURIComponent(name)}`)
      .pipe(map((res) => TopicMutationResponseSchema.parse(res)));
  }
}
