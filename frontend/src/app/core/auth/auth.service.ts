import {inject, Service, signal} from '@angular/core';
import {Router} from '@angular/router';
import {AuthResponse, LoginRequest, RegisterRequest, UserResponse} from './auth.models';
import {ApiService} from '../services/api.service';
import {Observable, tap} from 'rxjs';

@Service()
export class AuthService {
  apiService = inject(ApiService);
  router = inject(Router);

  currentUser = signal<UserResponse | null>(this.getCurrentUser());

  private saveSession(response: AuthResponse) {
    this.currentUser.set(response.user);

    localStorage.setItem('token', response.token);
    localStorage.setItem('user', JSON.stringify(response.user));
  }

  register(request: RegisterRequest) {
    return this.apiService.post<AuthResponse>('/auth/register', request)
      .pipe(tap((response) => this.saveSession(response)));
  }

  login(request: LoginRequest) {
    return this.apiService.post<AuthResponse>('/auth/login', request)
      .pipe(tap((response) => this.saveSession(response)));
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUser.set(null);

    return this.router.navigate(['/login']);
  }

  getToken() {
    return localStorage.getItem('token');
  }

  getCurrentUser(): UserResponse | null {
    const user = localStorage.getItem('user');
    return user ? (JSON.parse(user) as UserResponse) : null;
  }

  isLoggedIn() {
    return !!this.getToken();
  }
}
