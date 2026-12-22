import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommandConsoleComponent } from '../../shared/components/command-console/command-console.component';
import { MessagesStore } from './messages.store';

@Component({
  selector: 'app-messages',
  standalone: true,
  imports: [FormsModule, DatePipe, CommandConsoleComponent],
  templateUrl: './messages.component.html',
  styleUrl: './messages.component.scss',
})
export class MessagesComponent implements OnInit {
  readonly store = inject(MessagesStore);

  readonly selectedTopic = signal<string>('');
  readonly messageKey = signal<string>('');
  readonly messageValue = signal<string>('');

  readonly fromBeginning = signal<boolean>(true);
  readonly maxMessages = signal<number>(20);

  async ngOnInit(): Promise<void> {
    await this.store.dispatch({ type: 'LOAD_TOPICS' });
    const topics = this.store.topicNames();
    if (topics.length > 0 && !this.selectedTopic()) {
      this.selectedTopic.set(topics[0]);
    }
  }

  async produce(): Promise<void> {
    const topic = this.selectedTopic().trim();
    if (!topic) {
      return;
    }
    await this.store.dispatch({
      type: 'PRODUCE_MESSAGE',
      payload: {
        topic,
        key: this.messageKey().trim() || undefined,
        value: this.messageValue(),
      },
    });
    if (!this.store.error()) {
      this.messageValue.set('');
    }
  }

  async consume(): Promise<void> {
    const topic = this.selectedTopic().trim();
    if (!topic) {
      return;
    }
    await this.store.dispatch({
      type: 'CONSUME_MESSAGES',
      query: {
        topic,
        fromBeginning: this.fromBeginning(),
        maxMessages: Number(this.maxMessages()),
      },
    });
  }
}
