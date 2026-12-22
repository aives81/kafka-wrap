import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthSessionService } from './core/auth/auth-session.service';
import { ThemeService } from './core/theme/theme.service';
import { AuthStore } from './features/auth/auth.store';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {
  readonly session = inject(AuthSessionService);
  readonly themeService = inject(ThemeService);
  private readonly authStore = inject(AuthStore);

  async logout(): Promise<void> {
    await this.authStore.dispatch({ type: 'LOGOUT' });
  }
}
