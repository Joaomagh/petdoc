import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'PetDoc · Carteira de vacinação digital para pets',
    loadComponent: () => import('./pages/landing/landing').then((m) => m.Landing),
  },
  {
    path: 'login',
    title: 'Entrar · PetDoc',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/auth/login').then((m) => m.Login),
  },
  {
    path: 'cadastro',
    title: 'Criar conta · PetDoc',
    canActivate: [guestGuard],
    loadComponent: () => import('./pages/auth/register').then((m) => m.Register),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    children: [
      { path: 'dashboard', title: 'Painel · PetDoc', loadComponent: () => import('./pages/dashboard/dashboard').then((m) => m.Dashboard) },
      { path: 'pets/:id', title: 'Histórico do pet · PetDoc', loadComponent: () => import('./pages/pet-detail/pet-detail').then((m) => m.PetDetail) },
      { path: 'perfil', title: 'Meu perfil · PetDoc', loadComponent: () => import('./pages/profile/profile').then((m) => m.Profile) },
      { path: 'ajuda', title: 'Ajuda · PetDoc', loadComponent: () => import('./pages/help/help').then((m) => m.Help) },
    ],
  },
  {
    path: '**',
    title: 'Página não encontrada · PetDoc',
    loadComponent: () => import('./pages/not-found/not-found').then((m) => m.NotFound),
  },
];
