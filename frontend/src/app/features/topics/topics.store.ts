import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { extractApiError } from '../../core/config/api-response.model';
import { TopicsAction } from './topics.actions';
import { CreateTopicRequest, Topic } from './topics.model';
import { TopicsService } from './topics.service';

@Injectable({ providedIn: 'root' })
export class TopicsStore {
  private readonly service = inject(TopicsService);

  readonly topics = signal<Topic[]>([]);
  readonly selectedTopic = signal<Topic | null>(null);
  readonly includeInternal = signal<boolean>(false);
  readonly loading = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly lastCommand = signal<string | null>(null);
  readonly lastOutput = signal<string | null>(null);
  readonly lastCommandError = signal<boolean>(false);

  async dispatch(action: TopicsAction): Promise<void> {
    switch (action.type) {
      case 'LOAD_TOPICS':
        this.includeInternal.set(action.includeInternal);
        await this.loadTopics(action.includeInternal);
        break;
      case 'DESCRIBE_TOPIC':
        await this.describeTopic(action.name);
        break;
      case 'CREATE_TOPIC':
        await this.createTopic(action.payload);
        break;
      case 'UPDATE_PARTITIONS':
        await this.updatePartitions(action.name, action.partitions);
        break;
      case 'DELETE_TOPIC':
        await this.deleteTopic(action.name);
        break;
    }
  }

  private async loadTopics(includeInternal: boolean): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const res = await firstValueFrom(this.service.listTopics(includeInternal));
      this.topics.set(res.data ?? []);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, 'Impossible de charger la liste des topics.');
    } finally {
      this.loading.set(false);
    }
  }

  private async describeTopic(name: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.describeTopic(name));
      this.selectedTopic.set(res.data ?? null);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, `Impossible de décrire le topic "${name}".`);
    } finally {
      this.loading.set(false);
    }
  }

  private async createTopic(payload: CreateTopicRequest): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.createTopic(payload));
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
      this.successMessage.set(`Topic "${payload.name}" créé avec succès.`);
      const refreshed = await firstValueFrom(this.service.listTopics(this.includeInternal()));
      this.topics.set(refreshed.data ?? []);
    } catch (err) {
      this.handleError(err, 'Impossible de créer le topic.');
    } finally {
      this.loading.set(false);
    }
  }

  private async updatePartitions(name: string, partitions: number): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.updatePartitions(name, partitions));
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
      this.successMessage.set(`Partitions du topic "${name}" mises à jour (${partitions}).`);
      const [listRes, detailRes] = await Promise.all([
        firstValueFrom(this.service.listTopics(this.includeInternal())),
        firstValueFrom(this.service.describeTopic(name)),
      ]);
      this.topics.set(listRes.data ?? []);
      this.selectedTopic.set(detailRes.data ?? null);
    } catch (err) {
      this.handleError(err, 'Impossible de modifier le nombre de partitions.');
    } finally {
      this.loading.set(false);
    }
  }

  private async deleteTopic(name: string): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.service.deleteTopic(name));
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
      this.successMessage.set(`Topic "${name}" supprimé avec succès.`);
      if (this.selectedTopic()?.name === name) {
        this.selectedTopic.set(null);
      }
      const listRes = await firstValueFrom(this.service.listTopics(this.includeInternal()));
      this.topics.set(listRes.data ?? []);
    } catch (err) {
      this.handleError(err, `Impossible de supprimer le topic "${name}".`);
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
