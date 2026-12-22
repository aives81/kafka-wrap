import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { extractApiError } from '../../core/config/api-response.model';
import { TopicsService } from '../topics/topics.service';
import { MessagesAction } from './messages.actions';
import { ConsumeMessagesQuery, KafkaMessage, ProduceMessageRequest } from './messages.model';
import { MessagesService } from './messages.service';

@Injectable({ providedIn: 'root' })
export class MessagesStore {
  private readonly messagesService = inject(MessagesService);
  private readonly topicsService = inject(TopicsService);

  readonly topicNames = signal<string[]>([]);
  readonly messages = signal<KafkaMessage[]>([]);
  readonly loading = signal<boolean>(false);
  readonly error = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly lastCommand = signal<string | null>(null);
  readonly lastOutput = signal<string | null>(null);
  readonly lastCommandError = signal<boolean>(false);

  async dispatch(action: MessagesAction): Promise<void> {
    switch (action.type) {
      case 'LOAD_TOPICS':
        await this.loadTopics();
        break;
      case 'PRODUCE_MESSAGE':
        await this.produce(action.payload);
        break;
      case 'CONSUME_MESSAGES':
        await this.consume(action.query);
        break;
    }
  }

  private async loadTopics(): Promise<void> {
    try {
      const res = await firstValueFrom(this.topicsService.listTopics(false));
      this.topicNames.set((res.data ?? []).map((t) => t.name));
    } catch {
      // Keep existing list if load fails
    }
  }

  private async produce(payload: ProduceMessageRequest): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.messagesService.produce(payload));
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
      this.successMessage.set(`Message envoyé dans le topic "${payload.topic}".`);
    } catch (err) {
      this.handleError(err, "Impossible d'envoyer le message.");
    } finally {
      this.loading.set(false);
    }
  }

  private async consume(query: ConsumeMessagesQuery): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    this.successMessage.set(null);
    try {
      const res = await firstValueFrom(this.messagesService.consume(query));
      this.messages.set(res.data ?? []);
      this.recordCli(res.executedCommand ?? null, res.rawOutput ?? null, false);
    } catch (err) {
      this.handleError(err, `Impossible de lire les messages du topic "${query.topic}".`);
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
