import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { AuthService } from './auth.service';
import { PerfilResponse } from './models';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  carregar(): Observable<PerfilResponse> {
    return this.http.get<PerfilResponse>('/api/perfil');
  }

  atualizarDados(nome: string, email: string): Observable<PerfilResponse> {
    return this.http
      .put<PerfilResponse>('/api/perfil/dados', { nome, email })
      .pipe(tap((res) => res.dados && this.auth.usuario.update((atual) => ({ ...atual, ...res.dados! }))));
  }

  alterarSenha(senhaAtual: string, novaSenha: string): Observable<PerfilResponse> {
    return this.http.put<PerfilResponse>('/api/perfil/senha', { senhaAtual, novaSenha });
  }

  versao(): Observable<{ version: string }> {
    return this.http.get<{ version: string }>('/api/version');
  }
}
