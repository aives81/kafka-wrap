import { z } from 'zod';
import { createApiResponseSchema } from '../../core/config/api-response.model';

export const BrokerSchema = z.object({
  id: z.number().int(),
  host: z.string(),
  port: z.number().int(),
  rack: z.string().nullable(),
  apiVersionsCount: z.number().int(),
});

export const QuorumInfoSchema = z.object({
  clusterId: z.string().nullable(),
  leaderId: z.number().int().nullable(),
  leaderEpoch: z.number().int().nullable(),
  highWatermark: z.number().int().nullable(),
  voters: z.array(z.number().int()),
  observers: z.array(z.number().int()),
});

export type Broker = z.infer<typeof BrokerSchema>;
export type QuorumInfo = z.infer<typeof QuorumInfoSchema>;

export const BrokerListResponseSchema = createApiResponseSchema(z.array(BrokerSchema));
export const QuorumResponseSchema = createApiResponseSchema(QuorumInfoSchema);
