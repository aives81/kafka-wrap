import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommandConsoleComponent } from '../../shared/components/command-console/command-console.component';
import { Topic } from './topics.model';
import { TopicsStore } from './topics.store';

@Component({
  selector: 'app-topics',
  standalone: true,
  imports: [FormsModule, CommandConsoleComponent],
  templateUrl: './topics.component.html',
  styleUrl: './topics.component.scss',
})
export class TopicsComponent implements OnInit {
  readonly store = inject(TopicsStore);

  readonly newName = signal<string>('');
  readonly newPartitions = signal<number>(3);
  readonly newReplicationFactor = signal<number>(1);

  readonly alterPartitions = signal<number>(3);
  readonly topicToDelete = signal<string | null>(null);

  ngOnInit(): void {
    void this.store.dispatch({ type: 'LOAD_TOPICS', includeInternal: this.store.includeInternal() });
  }

  refresh(): void {
    void this.store.dispatch({ type: 'LOAD_TOPICS', includeInternal: this.store.includeInternal() });
  }

  toggleInternal(checked: boolean): void {
    void this.store.dispatch({ type: 'LOAD_TOPICS', includeInternal: checked });
  }

  async createTopic(): Promise<void> {
    await this.store.dispatch({
      type: 'CREATE_TOPIC',
      payload: {
        name: this.newName().trim(),
        partitions: Number(this.newPartitions()),
        replicationFactor: Number(this.newReplicationFactor()),
      },
    });
    if (!this.store.error()) {
      this.newName.set('');
    }
  }

  async selectTopic(topic: Topic): Promise<void> {
    this.alterPartitions.set(topic.partitionCount + 1);
    await this.store.dispatch({ type: 'DESCRIBE_TOPIC', name: topic.name });
  }

  async updatePartitions(): Promise<void> {
    const selected = this.store.selectedTopic();
    if (!selected) {
      return;
    }
    await this.store.dispatch({
      type: 'UPDATE_PARTITIONS',
      name: selected.name,
      partitions: Number(this.alterPartitions()),
    });
  }

  requestDelete(name: string): void {
    this.topicToDelete.set(name);
  }

  cancelDelete(): void {
    this.topicToDelete.set(null);
  }

  async confirmDelete(): Promise<void> {
    const target = this.topicToDelete();
    if (!target) {
      return;
    }
    this.topicToDelete.set(null);
    await this.store.dispatch({ type: 'DELETE_TOPIC', name: target });
  }
}
