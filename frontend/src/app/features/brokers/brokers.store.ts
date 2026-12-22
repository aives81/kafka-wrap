import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { extractApiError } from '../../core/config/api-response.model';
import { BrokersAction } from './brokers.actions';
import { Broker, QuorumInfo } from './brokers.model';
import { BrokersService } from './brokers.service';

@Injectable({ providedIn: 'root' })
export class BrokersStore {
  private readonly service = inject(BrokersService);

  readonly brokers = signal<Broker[]>([]);
  readonly quorum = signal<QuorumInfo | null>(null);
  readonly loading = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly lastCommand = signal<string | null>(null);
  readonly lastOutput = signal<string | null>(null);
  readonly lastCommandError = signal<boolean>(false);

  async dispatch(action: BrokersAction): Promise<void> {
    switch (action.type) {
      case 'LOAD_BROKERS':
        await this.loadBrokers();
        break;
      case 'LOAD_QUORUM':
        await this.loadQuorum();
        break;
    }
  }

  private async loadBrokers(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const res = await firstValueFrom(this.service.listBrokers());
      this.brokers.set(res.data ?? []);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, 'Impossible de récupérer les brokers.');
    } finally {
      this.loading.set(false);
    }
  }

  private async loadQuorum(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const res = await firstValueFrom(this.service.describeQuorum());
      this.quorum.set(res.data ?? null);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, 'Impossible de récupérer le statut du quorum KRaft.');
    } finally {
      this.loading.set(false);
    }
  }

  private recordCli(command: string | null, output: string | null, isError: boolean): void {
    if (command) {
      this.lastCommand.set(command);
      this.lastOutput.set(output);
      this.lastCommandError.set(isError);
    }
  }

  private handleError(err: unknown, fallback: string): void {
    const apiErr = extractApiError(err, fallback);
    this.error.set(apiErr.message);
    this.recordCli(apiErr.executedCommand, apiErr.rawOutput, true);
  }
}
