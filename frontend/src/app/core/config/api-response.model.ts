import { HttpErrorResponse } from '@angular/common/http';
import { z } from 'zod';

export function createApiResponseSchema<T extends z.ZodTypeAny>(dataSchema: T) {
  return z.object({
    success: z.boolean(),
    data: dataSchema.nullable(),
    executedCommand: z.string().nullable().optional(),
    rawOutput: z.string().nullable().optional(),
    error: z.string().nullable().optional(),
  });
}

export interface ApiErrorPayload {
  message: string;
  executedCommand: string | null;
  rawOutput: string | null;
}

export function extractApiError(err: unknown, fallbackMessage: string): ApiErrorPayload {
  if (err instanceof HttpErrorResponse && err.error && typeof err.error === 'object') {
    const body = err.error as Record<string, unknown>;
    return {
      message: typeof body['error'] === 'string' && body['error'] ? body['error'] : fallbackMessage,
      executedCommand: typeof body['executedCommand'] === 'string' ? body['executedCommand'] : null,
      rawOutput: typeof body['rawOutput'] === 'string' ? body['rawOutput'] : null,
    };
  }
  if (err instanceof Error) {
    return { message: err.message, executedCommand: null, rawOutput: null };
  }
  return { message: fallbackMessage, executedCommand: null, rawOutput: null };
}
