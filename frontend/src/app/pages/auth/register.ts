import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LucideEye, LucideEyeOff, LucideLoaderCircle, LucideTriangleExclamationPoint } from '@lucide/angular';
import { AuthService } from '../../core/auth.service';
import { mensagemDeErro } from '../../core/errors';
import { ToastService } from '../../core/toast.service';
import { AuthLayout } from './auth-layout';

function emailsIguais(grupo: AbstractControl): ValidationErrors | null {
  const { email, confirmacao } = grupo.value as { email: string; confirmacao: string };
  return confirmacao && email.trim().toLowerCase() !== confirmacao.trim().toLowerCase() ? { emailsDiferentes: true } : null;
}

@Component({
  selector: 'app-register',
  imports: [AuthLayout, ReactiveFormsModule, RouterLink, LucideEye, LucideEyeOff, LucideLoaderCircle, LucideTriangleExclamationPoint],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-auth-layout titulo="Crie sua conta" subtitulo="Grátis, rápido e sem cartão de crédito.">
      @if (erro()) {
        <div class="mb-6 flex items-center gap-2 rounded-xl bg-rose-50 p-3.5 text-sm font-medium text-rose-700 ring-1 ring-rose-600/15" role="alert">
          <svg lucideTriangleExclamationPoint [size]="18"></svg> {{ erro() }}
        </div>
      }

      <form [formGroup]="form" (ngSubmit)="cadastrar()" novalidate class="space-y-5">
        <div>
          <label class="label" for="nome">Nome completo</label>
          <input id="nome" class="input" formControlName="nome" autocomplete="name" placeholder="Como devemos te chamar?"
            [class.input-invalid]="invalido('nome')" />
          @if (invalido('nome')) { <p class="field-error">Informe seu nome.</p> }
        </div>
        <div class="grid gap-5 sm:grid-cols-2">
          <div>
            <label class="label" for="email">E-mail</label>
            <input id="email" type="email" class="input" formControlName="email" autocomplete="email" placeholder="voce@email.com"
              [class.input-invalid]="invalido('email')" />
            @if (invalido('email')) { <p class="field-error">E-mail inválido.</p> }
          </div>
          <div>
            <label class="label" for="confirmacao">Confirme o e-mail</label>
            <input id="confirmacao" type="email" class="input" formControlName="confirmacao" autocomplete="email" placeholder="Repita o e-mail"
              [class.input-invalid]="emailsDiferentes()" />
            @if (emailsDiferentes()) { <p class="field-error">Os e-mails não conferem.</p> }
          </div>
        </div>
        <div>
          <label class="label" for="senha">Senha</label>
          <div class="relative">
            <input id="senha" class="input pr-10" formControlName="senha" autocomplete="new-password" placeholder="Mínimo de 8 caracteres"
              [type]="mostrarSenha() ? 'text' : 'password'" [class.input-invalid]="invalido('senha')" />
            <button type="button" class="btn-icon absolute top-1/2 right-1 size-8 -translate-y-1/2" (click)="mostrarSenha.update((v) => !v)"
              [attr.aria-label]="mostrarSenha() ? 'Ocultar senha' : 'Mostrar senha'">
              @if (mostrarSenha()) { <svg lucideEyeOff [size]="18"></svg> } @else { <svg lucideEye [size]="18"></svg> }
            </button>
          </div>
          <div class="mt-2 flex gap-1.5" aria-hidden="true">
            @for (nivel of [1, 2, 3, 4]; track nivel) {
              <span class="h-1.5 flex-1 rounded-full transition" [class]="nivel <= forca().nivel ? forca().cor : 'bg-slate-200'"></span>
            }
          </div>
          <p class="hint">{{ invalido('senha') ? 'A senha precisa ter pelo menos 8 caracteres.' : forca().texto }}</p>
        </div>

        <button type="submit" class="btn-primary w-full py-3 text-base" [disabled]="enviando()">
          @if (enviando()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Criando conta... } @else { Criar conta }
        </button>
      </form>

      <p class="mt-8 text-center text-sm text-muted">Já tem conta? <a routerLink="/login" class="link">Entrar</a></p>
    </app-auth-layout>
  `,
})
export class Register {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  protected readonly mostrarSenha = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly form = inject(FormBuilder).nonNullable.group(
    {
      nome: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      confirmacao: ['', Validators.required],
      senha: ['', [Validators.required, Validators.minLength(8)]],
    },
    { validators: emailsIguais },
  );

  private readonly senha = toSignal(this.form.controls.senha.valueChanges, { initialValue: '' });

  protected readonly forca = computed(() => {
    const s = this.senha();
    let pontos = 0;
    if (s.length >= 8) pontos++;
    if (s.length >= 12) pontos++;
    if (/[A-Z]/.test(s) && /[a-z]/.test(s)) pontos++;
    if (/\d/.test(s) && /[^A-Za-z0-9]/.test(s)) pontos++;
    if (!s) return { nivel: 0, cor: '', texto: 'Use letras, números e símbolos para uma senha forte.' };
    if (s.length < 8) return { nivel: 1, cor: 'bg-rose-500', texto: 'Muito curta.' };
    const mapa = [
      { nivel: 1, cor: 'bg-rose-500', texto: 'Fraca.' },
      { nivel: 2, cor: 'bg-amber-400', texto: 'Razoável.' },
      { nivel: 3, cor: 'bg-brand-400', texto: 'Boa!' },
      { nivel: 4, cor: 'bg-brand-600', texto: 'Excelente!' },
    ];
    return mapa[Math.max(0, pontos - 1)];
  });

  protected invalido(campo: 'nome' | 'email' | 'confirmacao' | 'senha'): boolean {
    const c = this.form.controls[campo];
    return c.invalid && c.touched;
  }

  protected emailsDiferentes(): boolean {
    return this.form.hasError('emailsDiferentes') && this.form.controls.confirmacao.touched;
  }

  protected cadastrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { nome, email, senha } = this.form.getRawValue();
    this.erro.set('');
    this.enviando.set(true);
    this.auth.registrar(nome.trim(), email.trim(), senha).subscribe({
      next: (res) => {
        this.toast.success(res.mensagem || 'Conta criada! Faça login para continuar.');
        this.router.navigate(['/login'], { queryParams: { email: email.trim() } });
      },
      error: (erro) => {
        this.enviando.set(false);
        this.erro.set(mensagemDeErro(erro, 'Não foi possível criar a conta.'));
      },
    });
  }
}
