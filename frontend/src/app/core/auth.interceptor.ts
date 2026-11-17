import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { safeReturnUrl } from './auth.models';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const token = auth.token();
  const authenticated = !!token && request.url.startsWith('/api/') && !request.url.startsWith('/api/auth/');
  const outgoing = authenticated ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;
  return next(outgoing).pipe(catchError((error: unknown) => {
    if (error instanceof HttpErrorResponse && error.status === 401 && authenticated && token === auth.token()) {
      const retour = safeReturnUrl(router.url);
      auth.clear();
      void router.navigate(['/connexion'], { queryParams: { retour, expiree: 'true' } });
    }
    return throwError(() => error);
  }));
};
