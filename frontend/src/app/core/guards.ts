import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from './auth.service';

/** Telas da área logada: exige sessão válida. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth
    .verificarSessao()
    .pipe(map((ok) => ok || router.createUrlTree(['/login'], { queryParams: { voltar: state.url } })));
};

/** Login e cadastro: quem já está logado vai direto para o painel. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.verificarSessao().pipe(map((ok) => (ok ? router.createUrlTree(['/dashboard']) : true)));
};
