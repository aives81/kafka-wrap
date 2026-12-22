import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ThemeService } from '../../core/theme/theme.service';
import { AuthStore } from './auth.store';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  readonly store = inject(AuthStore);
  readonly themeService = inject(ThemeService);

  readonly email = signal<string>('kafka@admin.team');
  readonly password = signal<string>('password');

  async onSubmit(): Promise<void> {
    await this.store.dispatch({
      type: 'LOGIN',
      payload: {
        email: this.email().trim(),
        password: this.password(),
      },
    });
  }
}
