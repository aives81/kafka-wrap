import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'topics',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/topics/topics.component').then((m) => m.TopicsComponent),
  },
  {
    path: 'messages',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/messages/messages.component').then((m) => m.MessagesComponent),
  },
  {
    path: 'consumer-groups',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/consumer-groups/consumer-groups.component').then(
        (m) => m.ConsumerGroupsComponent
      ),
  },
  {
    path: 'brokers',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/brokers/brokers.component').then((m) => m.BrokersComponent),
  },
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'topics',
  },
  {
    path: '**',
    redirectTo: 'topics',
  },
];
