import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LucideEye, LucideEyeOff, LucideLoaderCircle, LucideLock, LucideMail, LucideTriangleExclamationPoint } from '@lucide/angular';
import { AuthService } from '../../core/auth.service';
import { mensagemDeErro } from '../../core/errors';
import { DemoButton } from '../../shared/demo-button';
import { AuthLayout } from './auth-layout';

@Component({
  selector: 'app-login',
  imports: [AuthLayout, DemoButton, ReactiveFormsModule, RouterLink, LucideMail, LucideLock, LucideEye, LucideEyeOff, LucideLoaderCircle, LucideTriangleExclamationPoint],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-auth-layout titulo="Bem-vindo de volta!" subtitulo="Entre para ver a carteirinha dos seus pets.">
      @if (sessaoExpirada) {
        <div class="mb-6 rounded-xl bg-amber-50 p-3.5 text-sm font-medium text-amber-800 ring-1 ring-amber-600/20">Sua sessão expirou. Entre novamente.</div>
      }
      @if (erro()) {
        <div class="mb-6 flex items-center gap-2 rounded-xl bg-rose-50 p-3.5 text-sm font-medium text-rose-700 ring-1 ring-rose-600/15" role="alert">
          <svg lucideTriangleExclamationPoint [size]="18"></svg> {{ erro() }}
        </div>
      }

      <form [formGroup]="form" (ngSubmit)="entrar()" novalidate class="space-y-5">
        <div>
          <label class="label" for="email">E-mail</label>
          <div class="relative">
            <svg lucideMail [size]="18" class="pointer-events-none absolute top-1/2 left-3.5 -translate-y-1/2 text-slate-400"></svg>
            <input id="email" type="email" class="input pl-10" formControlName="email" autocomplete="email" placeholder="voce@email.com"
              [class.input-invalid]="invalido('email')" />
          </div>
          @if (invalido('email')) { <p class="field-error">Informe um e-mail válido.</p> }
        </div>

        <div>
          <label class="label" for="senha">Senha</label>
          <div class="relative">
            <svg lucideLock [size]="18" class="pointer-events-none absolute top-1/2 left-3.5 -translate-y-1/2 text-slate-400"></svg>
            <input id="senha" class="input px-10" formControlName="senha" autocomplete="current-password" placeholder="Sua senha"
              [type]="mostrarSenha() ? 'text' : 'password'" [class.input-invalid]="invalido('senha')" />
            <button type="button" class="btn-icon absolute top-1/2 right-1 size-8 -translate-y-1/2" (click)="mostrarSenha.update((v) => !v)"
              [attr.aria-label]="mostrarSenha() ? 'Ocultar senha' : 'Mostrar senha'">
              @if (mostrarSenha()) { <svg lucideEyeOff [size]="18"></svg> } @else { <svg lucideEye [size]="18"></svg> }
            </button>
          </div>
          @if (invalido('senha')) { <p class="field-error">Informe sua senha.</p> }
        </div>

        <button type="submit" class="btn-primary w-full py-3 text-base" [disabled]="enviando()">
          @if (enviando()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Entrando... } @else { Entrar }
        </button>
      </form>

      <div class="my-6 flex items-center gap-3 text-xs font-medium tracking-wide text-slate-400 uppercase">
        <span class="h-px flex-1 bg-slate-200"></span> ou <span class="h-px flex-1 bg-slate-200"></span>
      </div>
      <app-demo-button texto="Entrar como visitante" classe="btn-secondary w-full py-3 text-base" />

      <p class="mt-8 text-center text-sm text-muted">
        Ainda não tem conta? <a routerLink="/cadastro" class="link">Cadastre-se grátis</a>
      </p>
    </app-auth-layout>
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly mostrarSenha = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly sessaoExpirada = this.route.snapshot.queryParamMap.get('sessao') === 'expirada';

  protected readonly form = inject(FormBuilder).nonNullable.group({
    email: [this.route.snapshot.queryParamMap.get('email') ?? '', [Validators.required, Validators.email]],
    senha: ['', Validators.required],
  });

  protected invalido(campo: 'email' | 'senha'): boolean {
    const c = this.form.controls[campo];
    return c.invalid && c.touched;
  }

  protected entrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, senha } = this.form.getRawValue();
    this.erro.set('');
    this.enviando.set(true);
    this.auth.login(email.trim(), senha).subscribe({
      next: (res) => {
        const voltar = this.route.snapshot.queryParamMap.get('voltar');
        this.router.navigateByUrl(voltar?.startsWith('/') ? voltar : res.redirectUrl || '/dashboard');
      },
      error: (erro) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'E-mail ou senha inválidos.'));
      },
    });
  }
}
