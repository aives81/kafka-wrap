import { z } from 'zod';
import { createApiResponseSchema } from '../../core/config/api-response.model';

export const ConsumerGroupSummarySchema = z.object({
  groupId: z.string(),
  state: z.string(),
});

export const MemberOffsetSchema = z.object({
  group: z.string(),
  topic: z.string(),
  partition: z.number().int(),
  currentOffset: z.number().int().nullable(),
  logEndOffset: z.number().int().nullable(),
  lag: z.number().int().nullable(),
  consumerId: z.string().nullable(),
  host: z.string().nullable(),
  clientId: z.string().nullable(),
});

export const ConsumerGroupDetailSchema = z.object({
  groupId: z.string(),
  state: z.string(),
  totalLag: z.number().int(),
  offsets: z.array(MemberOffsetSchema),
});

export type ConsumerGroupSummary = z.infer<typeof ConsumerGroupSummarySchema>;
export type MemberOffset = z.infer<typeof MemberOffsetSchema>;
export type ConsumerGroupDetail = z.infer<typeof ConsumerGroupDetailSchema>;

export const ConsumerGroupListResponseSchema = createApiResponseSchema(
  z.array(ConsumerGroupSummarySchema)
);
export const ConsumerGroupDetailResponseSchema = createApiResponseSchema(ConsumerGroupDetailSchema);
export const ConsumerGroupDeleteResponseSchema = createApiResponseSchema(
  z.record(z.string(), z.string())
);
