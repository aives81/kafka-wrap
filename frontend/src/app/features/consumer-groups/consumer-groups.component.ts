import { Component, OnInit, inject } from '@angular/core';
import { CommandConsoleComponent } from '../../shared/components/command-console/command-console.component';
import { ConsumerGroupsStore } from './consumer-groups.store';

@Component({
  selector: 'app-consumer-groups',
  standalone: true,
  imports: [CommandConsoleComponent],
  templateUrl: './consumer-groups.component.html',
  styleUrl: './consumer-groups.component.scss',
})
export class ConsumerGroupsComponent implements OnInit {
  readonly store = inject(ConsumerGroupsStore);

  ngOnInit(): void {
    void this.store.dispatch({ type: 'LOAD_GROUPS' });
  }

  refresh(): void {
    void this.store.dispatch({ type: 'LOAD_GROUPS' });
  }

  inspect(groupId: string): void {
    void this.store.dispatch({ type: 'DESCRIBE_GROUP', groupId });
  }

  remove(groupId: string): void {
    void this.store.dispatch({ type: 'DELETE_GROUP', groupId });
  }
}
