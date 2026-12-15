import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, map, of, shareReplay, tap } from 'rxjs';
import { LoginResponse, RegistroResponse, Usuario } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  readonly usuario = signal<Usuario | null>(null);
  readonly logado = computed(() => this.usuario() !== null);
  readonly primeiroNome = computed(() => this.usuario()?.nome?.split(' ')[0] ?? '');

  private verificacao$: Observable<boolean> | null = null;

  /** Consulta a sessão no backend uma única vez (resultado compartilhado entre guards). */
  verificarSessao(): Observable<boolean> {
    if (this.usuario()) return of(true);
    this.verificacao$ ??= this.http.get<LoginResponse>('/api/auth/status').pipe(
      tap((res) => this.usuario.set(res.usuario)),
      map(() => true),
      catchError(() => of(false)),
      tap(() => (this.verificacao$ = null)),
      shareReplay(1),
    );
    return this.verificacao$;
  }

  login(email: string, senha: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>('/api/auth/login', { email, senha })
      .pipe(tap((res) => this.usuario.set(res.usuario)));
  }

  registrar(nome: string, email: string, senha: string): Observable<RegistroResponse> {
    return this.http.post<RegistroResponse>('/api/auth/registro', { nome, email, senha });
  }

  logout(): void {
    this.http.post('/logout', null).subscribe({
      complete: () => this.encerrarLocalmente(),
      error: () => this.encerrarLocalmente(),
    });
  }

  /** Chamado quando a API responde 401 (sessão expirada) ou após logout. */
  encerrarLocalmente(expirou = false): void {
    this.usuario.set(null);
    this.router.navigate(['/login'], expirou ? { queryParams: { sessao: 'expirada' } } : {});
  }
}
