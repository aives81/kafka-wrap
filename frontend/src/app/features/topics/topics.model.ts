import { z } from 'zod';
import { createApiResponseSchema } from '../../core/config/api-response.model';

export const PartitionInfoSchema = z.object({
  partition: z.number().int(),
  leader: z.number().int(),
  replicas: z.array(z.number().int()),
  isr: z.array(z.number().int()),
});

export const TopicSchema = z.object({
  name: z.string(),
  partitionCount: z.number().int(),
  replicationFactor: z.number().int(),
  internal: z.boolean(),
  configs: z.record(z.string(), z.string()),
  partitions: z.array(PartitionInfoSchema),
});

export type PartitionInfo = z.infer<typeof PartitionInfoSchema>;
export type Topic = z.infer<typeof TopicSchema>;

export const CreateTopicRequestSchema = z.object({
  name: z
    .string()
    .trim()
    .min(1, 'Le nom du topic est obligatoire.')
    .regex(/^[a-zA-Z0-9._-]+$/, 'Caractères autorisés : lettres, chiffres, ., _, -'),
  partitions: z.number().int().min(1, 'Minimum 1 partition.'),
  replicationFactor: z.number().int().min(1, 'Minimum 1 réplica.'),
});

export type CreateTopicRequest = z.infer<typeof CreateTopicRequestSchema>;

export const UpdatePartitionsRequestSchema = z.object({
  partitions: z.number().int().min(1, 'Minimum 1 partition.'),
});

export type UpdatePartitionsRequest = z.infer<typeof UpdatePartitionsRequestSchema>;

export const TopicListResponseSchema = createApiResponseSchema(z.array(TopicSchema));
export const TopicDetailResponseSchema = createApiResponseSchema(TopicSchema);
export const TopicMutationResponseSchema = createApiResponseSchema(z.record(z.string(), z.unknown()));
