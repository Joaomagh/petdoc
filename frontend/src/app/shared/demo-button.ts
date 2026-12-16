import { ChangeDetectionStrategy, Component, inject, input, signal } from '@angular/core';
import { Router } from '@angular/router';
import { LucideLoaderCircle, LucideSparkles } from '@lucide/angular';
import { AuthService } from '../core/auth.service';
import { mensagemDeErro } from '../core/errors';
import { ToastService } from '../core/toast.service';

/** Botão "Entrar como visitante": cria uma conta demo com dados de exemplo e abre o painel. */
@Component({
  selector: 'app-demo-button',
  imports: [LucideSparkles, LucideLoaderCircle],
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { class: 'contents' },
  template: `
    <button type="button" [class]="classe()" [disabled]="carregando()" (click)="entrar()">
      @if (carregando()) {
        <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Preparando a demonstração...
      } @else {
        <svg lucideSparkles [size]="18"></svg> {{ texto() }}
      }
    </button>
  `,
})
export class DemoButton {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly texto = input('Testar sem cadastro');
  readonly classe = input('btn-secondary');

  protected readonly carregando = signal(false);

  protected entrar(): void {
    this.carregando.set(true);
    this.auth.entrarComoDemo().subscribe({
      next: (res) => {
        this.toast.success('Pronto! Esta é uma conta de demonstração com pets de exemplo.');
        this.router.navigateByUrl(res.redirectUrl || '/dashboard');
      },
      error: (erro) => {
        this.carregando.set(false);
        this.toast.error(mensagemDeErro(erro, 'Não foi possível abrir a demonstração agora.'));
      },
    });
  }
}
