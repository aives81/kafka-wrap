import { Component, OnInit, inject } from '@angular/core';
import { CommandConsoleComponent } from '../../shared/components/command-console/command-console.component';
import { BrokersStore } from './brokers.store';

@Component({
  selector: 'app-brokers',
  standalone: true,
  imports: [CommandConsoleComponent],
  templateUrl: './brokers.component.html',
  styleUrl: './brokers.component.scss',
})
export class BrokersComponent implements OnInit {
  readonly store = inject(BrokersStore);

  async ngOnInit(): Promise<void> {
    await this.store.dispatch({ type: 'LOAD_BROKERS' });
    await this.store.dispatch({ type: 'LOAD_QUORUM' });
  }

  refreshBrokers(): void {
    void this.store.dispatch({ type: 'LOAD_BROKERS' });
  }

  refreshQuorum(): void {
    void this.store.dispatch({ type: 'LOAD_QUORUM' });
  }
}
