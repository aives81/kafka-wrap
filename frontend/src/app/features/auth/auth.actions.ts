import { LoginRequest } from './auth.model';

export type AuthAction =
  | { type: 'LOGIN'; payload: LoginRequest }
  | { type: 'LOGOUT' };
