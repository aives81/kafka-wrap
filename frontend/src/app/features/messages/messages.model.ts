import { z } from 'zod';
import { createApiResponseSchema } from '../../core/config/api-response.model';

export const KafkaMessageSchema = z.object({
  partition: z.number().int().nullable(),
  offset: z.number().int().nullable(),
  timestamp: z.number().int().nullable(),
  key: z.string().nullable(),
  value: z.string(),
});

export type KafkaMessage = z.infer<typeof KafkaMessageSchema>;

export const ProduceMessageRequestSchema = z.object({
  topic: z.string().trim().min(1, 'Sélectionnez un topic.'),
  key: z.string().optional(),
  value: z.string().min(1, 'Le contenu du message est obligatoire.'),
});

export type ProduceMessageRequest = z.infer<typeof ProduceMessageRequestSchema>;

export const ConsumeMessagesQuerySchema = z.object({
  topic: z.string().trim().min(1, 'Sélectionnez un topic.'),
  fromBeginning: z.boolean(),
  maxMessages: z.number().int().min(1).max(200),
});

export type ConsumeMessagesQuery = z.infer<typeof ConsumeMessagesQuerySchema>;

export const ProduceResponseSchema = createApiResponseSchema(z.record(z.string(), z.unknown()));
export const ConsumeResponseSchema = createApiResponseSchema(z.array(KafkaMessageSchema));
