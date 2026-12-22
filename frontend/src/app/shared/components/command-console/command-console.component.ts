import { Component, input, signal } from '@angular/core';

@Component({
  selector: 'app-command-console',
  standalone: true,
  templateUrl: './command-console.component.html',
  styleUrl: './command-console.component.scss',
})
export class CommandConsoleComponent {
  readonly command = input<string | null>(null);
  readonly output = input<string | null>(null);
  readonly isError = input<boolean>(false);

  readonly showOutput = signal<boolean>(true);
  readonly copied = signal<boolean>(false);

  toggleOutput(): void {
    this.showOutput.update((visible) => !visible);
  }

  async copyCommand(): Promise<void> {
    const cmd = this.command();
    if (!cmd) {
      return;
    }
    try {
      await navigator.clipboard.writeText(cmd);
      this.copied.set(true);
      setTimeout(() => this.copied.set(false), 1800);
    } catch {
      // Clipboard API unavailable
    }
  }
}
