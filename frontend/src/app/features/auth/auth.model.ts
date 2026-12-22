import { z } from 'zod';
import { createApiResponseSchema } from '../../core/config/api-response.model';

export const LoginRequestSchema = z.object({
  email: z.string().email("Format d'email invalide."),
  password: z.string().min(1, 'Le mot de passe est obligatoire.'),
});

export type LoginRequest = z.infer<typeof LoginRequestSchema>;

export const LoginDataSchema = z.object({
  token: z.string().min(1),
  email: z.string().email(),
  expiresAt: z.string(),
});

export type LoginData = z.infer<typeof LoginDataSchema>;

export const LoginApiResponseSchema = createApiResponseSchema(LoginDataSchema);
export type LoginApiResponse = z.infer<typeof LoginApiResponseSchema>;
