import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/** Se a API responder 401 em uma rota protegida, a sessão expirou: volta para o login. */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  return next(req).pipe(
    catchError((erro: unknown) => {
      const rotaDeAuth = req.url.startsWith('/api/auth/');
      if (erro instanceof HttpErrorResponse && erro.status === 401 && !rotaDeAuth && auth.logado()) {
        auth.encerrarLocalmente(true);
      }
      return throwError(() => erro);
    }),
  );
};
