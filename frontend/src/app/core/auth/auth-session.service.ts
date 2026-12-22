import { Injectable, computed, signal } from '@angular/core';
import { API_CONFIG } from '../config/api.config';

@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  private readonly tokenSignal = signal<string | null>(this.readStorage(API_CONFIG.tokenStorageKey));
  private readonly emailSignal = signal<string | null>(this.readStorage(API_CONFIG.emailStorageKey));

  readonly token = this.tokenSignal.asReadonly();
  readonly email = this.emailSignal.asReadonly();
  readonly isAuthenticated = computed(() => Boolean(this.tokenSignal()));

  setSession(token: string, email: string): void {
    this.tokenSignal.set(token);
    this.emailSignal.set(email);
    try {
      localStorage.setItem(API_CONFIG.tokenStorageKey, token);
      localStorage.setItem(API_CONFIG.emailStorageKey, email);
    } catch {
      // Ignore storage errors
    }
  }

  clearSession(): void {
    this.tokenSignal.set(null);
    this.emailSignal.set(null);
    try {
      localStorage.removeItem(API_CONFIG.tokenStorageKey);
      localStorage.removeItem(API_CONFIG.emailStorageKey);
    } catch {
      // Ignore storage errors
    }
  }

  private readStorage(key: string): string | null {
    try {
      return localStorage.getItem(key);
    } catch {
      return null;
    }
  }
}
