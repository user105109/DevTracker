import {HttpErrorResponse, HttpInterceptorFn} from '@angular/common/http';
import {AuthService} from './auth.service';
import {inject} from '@angular/core';
import {Router} from '@angular/router';
import {catchError, throwError} from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.getToken();

  const isAuthEndpoint = req.url.includes('/auth');

  const authReq = token && !isAuthEndpoint ? req.clone(
    {
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    }
  ) : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !req.url.includes('/auth/login')) {
        authService.logout();
        router.navigateByUrl('/login');
      }

      return throwError(() => error);
    })
  );

};
