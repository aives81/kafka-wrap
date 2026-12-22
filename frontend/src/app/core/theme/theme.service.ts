import { Injectable, signal } from '@angular/core';
import { API_CONFIG } from '../config/api.config';

export type ThemeMode = 'dark' | 'light';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  readonly theme = signal<ThemeMode>(this.loadInitialTheme());

  constructor() {
    this.applyTheme(this.theme());
  }

  toggle(): void {
    const next: ThemeMode = this.theme() === 'dark' ? 'light' : 'dark';
    this.theme.set(next);
    this.applyTheme(next);
    try {
      localStorage.setItem(API_CONFIG.themeStorageKey, next);
    } catch {
      // Ignore storage errors in restricted environments
    }
  }

  private loadInitialTheme(): ThemeMode {
    try {
      const saved = localStorage.getItem(API_CONFIG.themeStorageKey);
      if (saved === 'light' || saved === 'dark') {
        return saved;
      }
    } catch {
      // Fallback to dark theme
    }
    return 'dark';
  }

  private applyTheme(mode: ThemeMode): void {
    document.documentElement.setAttribute('data-theme', mode);
  }
}
