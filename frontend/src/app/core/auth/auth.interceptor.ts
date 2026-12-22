import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthSessionService } from './auth-session.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(AuthSessionService);
  const router = inject(Router);

  const isApiRequest = req.url.startsWith('/api');
  const isLoginRequest = req.url.startsWith('/api/auth/login');
  const token = session.token();

  const authReq =
    isApiRequest && !isLoginRequest && token
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(authReq).pipe(
    catchError((err: unknown) => {
      if (
        err instanceof HttpErrorResponse &&
        isApiRequest &&
        !isLoginRequest &&
        (err.status === 401 || err.status === 403)
      ) {
        session.clearSession();
        void router.navigate(['/login']);
      }
      return throwError(() => err);
    })
  );
};
