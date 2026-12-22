import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { extractApiError } from '../../core/config/api-response.model';
import { ConsumerGroupsAction } from './consumer-groups.actions';
import { ConsumerGroupDetail, ConsumerGroupSummary } from './consumer-groups.model';
import { ConsumerGroupsService } from './consumer-groups.service';

@Injectable({ providedIn: 'root' })
export class ConsumerGroupsStore {
  private readonly service = inject(ConsumerGroupsService);

  readonly groups = signal<ConsumerGroupSummary[]>([]);
  readonly selectedGroup = signal<ConsumerGroupDetail | null>(null);
  readonly loading = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly lastCommand = signal<string | null>(null);
  readonly lastOutput = signal<string | null>(null);
  readonly lastCommandError = signal<boolean>(false);

  async dispatch(action: ConsumerGroupsAction): Promise<void> {
    switch (action.type) {
      case 'LOAD_GROUPS':
        await this.loadGroups();
        break;
      case 'DESCRIBE_GROUP':
        await this.describeGroup(action.groupId);
        break;
      case 'DELETE_GROUP':
        await this.deleteGroup(action.groupId);
        break;
    }
  }

  private async loadGroups(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const res = await firstValueFrom(this.service.listGroups());
      this.groups.set(res.data ?? []);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, 'Impossible de charger les consumer groups.');
    } finally {
      this.loading.set(false);
    }
  }

  private async describeGroup(groupId: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.describeGroup(groupId));
      this.selectedGroup.set(res.data ?? null);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, `Impossible d'inspecter le consumer group "${groupId}".`);
    } finally {
      this.loading.set(false);
    }
  }

  private async deleteGroup(groupId: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.deleteGroup(groupId));
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
      this.successMessage.set(`Consumer group "${groupId}" supprimé.`);
      if (this.selectedGroup()?.groupId === groupId) {
        this.selectedGroup.set(null);
      }
      const listRes = await firstValueFrom(this.service.listGroups());
      this.groups.set(listRes.data ?? []);
    } catch (err) {
      this.handleError(err, `Impossible de supprimer le consumer group "${groupId}".`);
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
