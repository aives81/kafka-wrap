import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthSessionService } from '../../core/auth/auth-session.service';
import { extractApiError } from '../../core/config/api-response.model';
import { AuthAction } from './auth.actions';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AuthStore {
  private readonly authService = inject(AuthService);
  private readonly session = inject(AuthSessionService);
  private readonly router = inject(Router);

  readonly loading = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly lastCommand = signal<string | null>(null);
  readonly lastOutput = signal<string | null>(null);

  async dispatch(action: AuthAction): Promise<void> {
    switch (action.type) {
      case 'LOGIN':
        await this.login(action.payload.email, action.payload.password);
        break;
      case 'LOGOUT':
        await this.logout();
        break;
    }
  }

  private async login(email: string, password: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);

    try {
      const response = await firstValueFrom(this.authService.login({ email, password }));
      if (!response.success || !response.data) {
        this.error.set(response.error ?? 'Échec de la connexion.');
        return;
      }
      this.session.setSession(response.data.token, response.data.email);
      await this.router.navigate(['/topics']);
    } catch (err) {
      const apiErr = extractApiError(err, 'Email ou mot de passe incorrect.');
      this.error.set(apiErr.message);
    } finally {
      this.loading.set(false);
    }
  }

  private async logout(): Promise<void> {
    try {
      await firstValueFrom(this.authService.logout());
    } catch {
      // Ignore logout API errors
    } finally {
      this.session.clearSession();
      await this.router.navigate(['/login']);
    }
  }
}
