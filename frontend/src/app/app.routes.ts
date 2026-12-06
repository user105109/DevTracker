import { Routes } from '@angular/router';
import {authGuard, guestGuard} from './core/auth/auth-guard';
import {Register} from './features/auth/register/register';
import { Login } from "./features/auth/login/login";

export const routes: Routes = [
  { path: '', redirectTo: '/my-competencies', pathMatch: 'full' },

  { path: 'login', canActivate: [guestGuard], component: Login },
  { path: 'register', canActivate: [guestGuard], component: Register },

  {
    path: 'my-competencies',
    canActivate: [authGuard],
    loadComponent: () => import('./features/my-competencies/my-competencies').then(m => m.MyCompetencies)
  },
  // {
  //   path: 'competencies/new',
  //   canActivate: [authGuard],
  //   loadComponent: () => import('./components/competencies/competencies.component').then(m => m.CompetenciesComponent)
  // },
  // {
  //   path: 'want-to-learn',
  //   canActivate: [authGuard],
  //   loadComponent: () => import('./components/want-to-learn/want-to-learn.component').then(m => m.WantToLearnComponent)
  // },
  // {
  //   path: 'categories',
  //   canActivate: [authGuard],
  //   loadComponent: () => import('./components/categories/categories.component').then(m => m.CategoriesComponent)
  // },

  { path: '**', redirectTo: '/my-competencies'}
];
