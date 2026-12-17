import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { LucideEye, LucideEyeOff, LucideKeyRound, LucideLoaderCircle, LucideSave, LucideUserRound } from '@lucide/angular';
import { AuthService } from '../../core/auth.service';
import { mensagemDeErro } from '../../core/errors';
import { ProfileService } from '../../core/profile.service';
import { ToastService } from '../../core/toast.service';

function senhasIguais(grupo: AbstractControl): ValidationErrors | null {
  const { novaSenha, confirmacao } = grupo.value as { novaSenha: string; confirmacao: string };
  return confirmacao && novaSenha !== confirmacao ? { senhasDiferentes: true } : null;
}

@Component({
  selector: 'app-profile',
  imports: [ReactiveFormsModule, LucideUserRound, LucideKeyRound, LucideSave, LucideLoaderCircle, LucideEye, LucideEyeOff],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="mx-auto max-w-4xl px-4 py-8 sm:px-6 sm:py-10">
      <div class="animate-fade-up flex items-center gap-5">
        <span class="grid size-16 place-items-center rounded-2xl bg-gradient-to-br from-brand-400 to-brand-600 text-2xl font-extrabold text-white shadow-soft">{{ inicial() }}</span>
        <div class="min-w-0">
          <h1 class="truncate text-3xl font-extrabold tracking-tight">Meu perfil</h1>
          <p class="truncate text-muted">{{ auth.ehDemo() ? 'Conta de demonstração' : auth.usuario()?.email }}</p>
        </div>
      </div>

      <div class="mt-8 grid gap-6 lg:grid-cols-2">
        <!-- Dados pessoais -->
        <section class="card p-6">
          <h2 class="flex items-center gap-2 text-lg font-bold"><svg lucideUserRound [size]="20" class="text-brand-600"></svg> Dados pessoais</h2>
          @if (auth.ehDemo()) {
            <p class="mt-3 rounded-xl bg-sun-100/70 p-3.5 text-sm text-amber-900 ring-1 ring-sun-300/60">
              Na demonstração os dados do perfil ficam fixos. Crie sua conta para usar seu nome e receber lembretes no seu e-mail.
            </p>
          } @else {
            <p class="mt-1 text-sm text-muted">Usados no login e nos lembretes por e-mail.</p>
          }
          <form [formGroup]="dados" (ngSubmit)="salvarDados()" novalidate class="mt-6 space-y-5">
            <div>
              <label class="label" for="perfil-nome">Nome</label>
              <input id="perfil-nome" class="input" formControlName="nome" autocomplete="name" [class.input-invalid]="dados.controls.nome.invalid && dados.controls.nome.touched" />
              @if (dados.controls.nome.invalid && dados.controls.nome.touched) { <p class="field-error">Informe seu nome.</p> }
            </div>
            <div>
              <label class="label" for="perfil-email">E-mail</label>
              <input id="perfil-email" type="email" class="input" formControlName="email" autocomplete="email" [class.input-invalid]="dados.controls.email.invalid && dados.controls.email.touched" />
              @if (dados.controls.email.invalid && dados.controls.email.touched) { <p class="field-error">E-mail inválido.</p> }
            </div>
            <button type="submit" class="btn-primary" [disabled]="auth.ehDemo() || salvandoDados() || dados.pristine">
              @if (salvandoDados()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Salvando... } @else { <svg lucideSave [size]="18"></svg> Salvar dados }
            </button>
          </form>
        </section>

        <!-- Senha -->
        <section class="card p-6">
          <h2 class="flex items-center gap-2 text-lg font-bold"><svg lucideKeyRound [size]="20" class="text-brand-600"></svg> Alterar senha</h2>
          @if (auth.ehDemo()) {
            <p class="mt-3 rounded-xl bg-sun-100/70 p-3.5 text-sm text-amber-900 ring-1 ring-sun-300/60">
              Contas de demonstração não têm senha: o acesso é só por esta sessão. Crie sua conta para definir uma senha.
            </p>
          } @else {
          <p class="mt-1 text-sm text-muted">Recomendamos uma senha longa e que você não use em outros sites.</p>
          <form [formGroup]="senha" (ngSubmit)="alterarSenha()" novalidate class="mt-6 space-y-5">
            @for (campo of camposSenha; track campo.nome) {
              <div>
                <label class="label" [for]="'senha-' + campo.nome">{{ campo.label }}</label>
                <div class="relative">
                  <input [id]="'senha-' + campo.nome" class="input pr-10" [formControlName]="campo.nome" [autocomplete]="campo.autocomplete"
                    [type]="mostrarSenhas() ? 'text' : 'password'" [class.input-invalid]="erroSenha(campo.nome)" />
                  <button type="button" class="btn-icon absolute top-1/2 right-1 size-8 -translate-y-1/2" (click)="mostrarSenhas.update((v) => !v)"
                    [attr.aria-label]="mostrarSenhas() ? 'Ocultar senhas' : 'Mostrar senhas'">
                    @if (mostrarSenhas()) { <svg lucideEyeOff [size]="18"></svg> } @else { <svg lucideEye [size]="18"></svg> }
                  </button>
                </div>
                @if (erroSenha(campo.nome); as erro) { <p class="field-error">{{ erro }}</p> }
              </div>
            }
            <button type="submit" class="btn-primary" [disabled]="salvandoSenha()">
              @if (salvandoSenha()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Alterando... } @else { <svg lucideKeyRound [size]="18"></svg> Alterar senha }
            </button>
          </form>
          }
        </section>
      </div>
    </div>
  `,
})
export class Profile {
  protected readonly auth = inject(AuthService);
  private readonly perfil = inject(ProfileService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly salvandoDados = signal(false);
  protected readonly salvandoSenha = signal(false);
  protected readonly mostrarSenhas = signal(false);
  protected readonly inicial = computed(() => (this.auth.usuario()?.nome?.trim()[0] ?? '?').toUpperCase());

  protected readonly camposSenha = [
    { nome: 'senhaAtual', label: 'Senha atual', autocomplete: 'current-password' },
    { nome: 'novaSenha', label: 'Nova senha', autocomplete: 'new-password' },
    { nome: 'confirmacao', label: 'Confirme a nova senha', autocomplete: 'new-password' },
  ] as const;

  protected readonly dados = this.fb.group({
    nome: [this.auth.usuario()?.nome ?? '', [Validators.required, Validators.maxLength(100)]],
    email: [this.auth.usuario()?.email ?? '', [Validators.required, Validators.email]],
  });

  protected readonly senha = this.fb.group(
    {
      senhaAtual: ['', Validators.required],
      novaSenha: ['', [Validators.required, Validators.minLength(8)]],
      confirmacao: ['', Validators.required],
    },
    { validators: senhasIguais },
  );

  constructor() {
    this.perfil.carregar().subscribe({
      next: (res) => {
        if (res.dados) this.dados.reset(res.dados);
        if (this.auth.ehDemo()) this.dados.disable();
      },
    });
  }

  protected erroSenha(campo: 'senhaAtual' | 'novaSenha' | 'confirmacao'): string | null {
    const c = this.senha.controls[campo];
    if (!c.touched) return null;
    if (c.hasError('required')) return 'Campo obrigatório.';
    if (c.hasError('minlength')) return 'Use pelo menos 8 caracteres.';
    if (campo === 'confirmacao' && this.senha.hasError('senhasDiferentes')) return 'As senhas não conferem.';
    return null;
  }

  protected salvarDados(): void {
    if (this.dados.invalid) {
      this.dados.markAllAsTouched();
      return;
    }
    const { nome, email } = this.dados.getRawValue();
    this.salvandoDados.set(true);
    this.perfil.atualizarDados(nome.trim(), email.trim()).subscribe({
      next: (res) => {
        this.salvandoDados.set(false);
        this.dados.markAsPristine();
        this.toast.success(res.mensagem || 'Dados atualizados!');
      },
      error: (erro) => {
        this.salvandoDados.set(false);
        this.toast.error(mensagemDeErro(erro, 'Não foi possível atualizar seus dados.'));
      },
    });
  }

  protected alterarSenha(): void {
    if (this.senha.invalid) {
      this.senha.markAllAsTouched();
      return;
    }
    const { senhaAtual, novaSenha } = this.senha.getRawValue();
    this.salvandoSenha.set(true);
    this.perfil.alterarSenha(senhaAtual, novaSenha).subscribe({
      next: (res) => {
        this.salvandoSenha.set(false);
        this.senha.reset();
        this.toast.success(res.mensagem || 'Senha alterada!');
      },
      error: (erro) => {
        this.salvandoSenha.set(false);
        this.toast.error(mensagemDeErro(erro, 'Não foi possível alterar a senha.'));
      },
    });
  }
}
