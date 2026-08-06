import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  {
    path: 'login',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/register/register').then((m) => m.Register),
  },
  {
    path: 'verify-otp',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/verify-otp/verify-otp').then((m) => m.VerifyOtp),
  },
  {
    path: 'login-otp',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login-otp/login-otp').then((m) => m.LoginOtp),
  },
  {
    path: 'forgot-password',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/forgot-password/forgot-password').then((m) => m.ForgotPassword),
  },
  {
    path: 'reset-password',
    canActivate: [guestGuard],
    loadComponent: () =>
      import('./features/auth/reset-password/reset-password').then((m) => m.ResetPassword),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'tickets',
        loadComponent: () =>
          import('./features/tickets/ticket-list/ticket-list').then((m) => m.TicketList),
      },
      {
        path: 'tickets/new',
        loadComponent: () =>
          import('./features/tickets/ticket-form/ticket-form').then((m) => m.TicketForm),
      },
      {
        path: 'tickets/:id/edit',
        loadComponent: () =>
          import('./features/tickets/ticket-form/ticket-form').then((m) => m.TicketForm),
      },
      {
        path: 'tickets/:id',
        loadComponent: () =>
          import('./features/tickets/ticket-detail/ticket-detail').then((m) => m.TicketDetail),
      },
      {
        path: 'groups',
        loadComponent: () => import('./features/groups/group-chat/group-chat').then((m) => m.GroupChat),
      },
      {
        path: 'groups/:id',
        loadComponent: () => import('./features/groups/group-chat/group-chat').then((m) => m.GroupChat),
      },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
