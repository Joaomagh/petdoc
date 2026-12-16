import { ChangeDetectionStrategy, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import {
  LucideChevronDown,
  LucideCircleQuestionMark,
  LucideLayoutDashboard,
  LucideLogOut,
  LucideSparkles,
  LucideUserRound,
} from '@lucide/angular';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { ConfirmService } from '../core/confirm.service';
import { ProfileService } from '../core/profile.service';
import { Brand } from './brand';
import { GithubIcon } from './github-icon';

/** Moldura da área logada: cabeçalho, conteúdo da rota e rodapé. */
@Component({
  selector: 'app-shell',
  imports: [
    RouterOutlet, RouterLink, RouterLinkActive, Brand, GithubIcon,
    LucideLayoutDashboard, LucideCircleQuestionMark, LucideUserRound, LucideLogOut, LucideChevronDown, LucideSparkles,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '(document:click)': 'fecharMenuAoClicarFora($event)', '(document:keydown.escape)': 'menuAberto.set(false)' },
  template: `
    <div class="flex min-h-dvh flex-col">
      <header class="sticky top-0 z-40 border-b border-slate-200/70 bg-white/80 backdrop-blur-lg">
        <div class="mx-auto flex h-16 max-w-6xl items-center gap-6 px-4 sm:px-6">
          <app-brand link="/dashboard" />

          <nav class="hidden items-center gap-1 md:flex" aria-label="Principal">
            <a routerLink="/dashboard" routerLinkActive="!bg-brand-50 !text-brand-700" class="btn-ghost py-2">
              <svg lucideLayoutDashboard [size]="18"></svg> Painel
            </a>
            <a routerLink="/ajuda" routerLinkActive="!bg-brand-50 !text-brand-700" class="btn-ghost py-2">
              <svg lucideCircleQuestionMark [size]="18"></svg> Ajuda
            </a>
          </nav>

          <div class="relative ml-auto" #menu>
            <button
              type="button"
              class="flex items-center gap-2.5 rounded-full py-1 pr-2.5 pl-1 transition hover:bg-slate-100"
              (click)="menuAberto.update((v) => !v)"
              [attr.aria-expanded]="menuAberto()"
              aria-haspopup="menu"
            >
              <span class="grid size-8 place-items-center rounded-full bg-gradient-to-br from-brand-400 to-brand-600 text-sm font-bold text-white">
                {{ iniciais() }}
              </span>
              <span class="hidden text-sm font-semibold sm:block">{{ auth.primeiroNome() || 'Minha conta' }}</span>
              <svg lucideChevronDown [size]="16" class="text-muted transition" [class.rotate-180]="menuAberto()"></svg>
            </button>

            @if (menuAberto()) {
              <div class="animate-pop absolute right-0 mt-2 w-64 origin-top-right rounded-2xl bg-white p-1.5 shadow-lift ring-1 ring-slate-900/5" role="menu">
                <div class="border-b border-slate-100 px-3 pt-2 pb-3">
                  <p class="truncate text-sm font-semibold">{{ auth.usuario()?.nome }}</p>
                  <p class="truncate text-xs text-muted">{{ auth.usuario()?.email }}</p>
                </div>
                <a routerLink="/dashboard" class="menu-item flex md:hidden" role="menuitem" (click)="menuAberto.set(false)">
                  <svg lucideLayoutDashboard [size]="18"></svg> Painel
                </a>
                <a routerLink="/perfil" class="menu-item flex" role="menuitem" (click)="menuAberto.set(false)">
                  <svg lucideUserRound [size]="18"></svg> Meu perfil
                </a>
                <a routerLink="/ajuda" class="menu-item flex md:hidden" role="menuitem" (click)="menuAberto.set(false)">
                  <svg lucideCircleQuestionMark [size]="18"></svg> Central de ajuda
                </a>
                <button type="button" class="menu-item flex w-full text-rose-600 hover:!bg-rose-50" role="menuitem" (click)="sair()">
                  <svg lucideLogOut [size]="18"></svg> Sair
                </button>
              </div>
            }
          </div>
        </div>
      </header>

      @if (auth.ehDemo()) {
        <div class="border-b border-sun-300/60 bg-sun-100/70">
          <div class="mx-auto flex max-w-6xl flex-col gap-2 px-4 py-2.5 text-sm text-amber-900 sm:flex-row sm:items-center sm:justify-between sm:px-6">
            <p class="flex items-center gap-2">
              <svg lucideSparkles [size]="16" class="shrink-0"></svg>
              <span><strong>Conta de demonstração.</strong> Fique à vontade para mexer: os dados são apagados automaticamente em até 24h.</span>
            </p>
            <button type="button" class="link shrink-0 text-left font-semibold" (click)="criarContaReal()">Criar minha conta de verdade</button>
          </div>
        </div>
      }

      <main class="flex-1">
        <router-outlet />
      </main>

      <footer class="border-t border-slate-200/70 bg-white">
        <div class="mx-auto flex max-w-6xl flex-col items-center justify-between gap-3 px-4 py-6 text-sm text-muted sm:flex-row sm:px-6">
          <p>© {{ ano }} PetDoc · feito com carinho para quem cuida 🐾</p>
          <div class="flex items-center gap-4">
            @if (versao()) { <span class="badge-neutral">v{{ versao() }}</span> }
            <a routerLink="/ajuda" class="hover:text-ink">Ajuda</a>
            <a href="https://github.com/Joaomagh/petdoc" target="_blank" rel="noopener" class="flex items-center gap-1.5 hover:text-ink">
              <app-github-icon [size]="16" /> Código-fonte
            </a>
          </div>
        </div>
      </footer>
    </div>
  `,
  styles: `
    .menu-item {
      align-items: center; gap: 0.75rem; border-radius: 0.75rem;
      padding: 0.6rem 0.75rem; font-size: 0.875rem; font-weight: 500; transition: background 0.15s;
    }
    .menu-item:hover { background: var(--color-slate-100); }
  `,
})
export class Shell {
  protected readonly auth = inject(AuthService);
  private readonly confirm = inject(ConfirmService);
  private readonly menu = viewChild.required<ElementRef<HTMLElement>>('menu');

  protected readonly menuAberto = signal(false);
  protected readonly ano = new Date().getFullYear();
  protected readonly versao = toSignal(
    inject(ProfileService).versao().pipe(map((v) => v.version), catchError(() => of(''))),
  );

  protected iniciais(): string {
    const partes = (this.auth.usuario()?.nome ?? '').trim().split(/\s+/).filter(Boolean);
    return ((partes[0]?.[0] ?? '') + (partes.length > 1 ? partes.at(-1)![0] : '')).toUpperCase() || '?';
  }

  protected fecharMenuAoClicarFora(evento: MouseEvent): void {
    if (this.menuAberto() && !this.menu().nativeElement.contains(evento.target as Node)) {
      this.menuAberto.set(false);
    }
  }

  /** Sai da conta demo e leva direto para o cadastro. */
  protected criarContaReal(): void {
    this.auth.logout('/cadastro');
  }

  protected async sair(): Promise<void> {
    this.menuAberto.set(false);
    const ok = await this.confirm.ask({
      titulo: 'Sair da conta?',
      mensagem: 'Você precisará fazer login novamente para acessar seus pets.',
      confirmar: 'Sair',
    });
    if (ok) this.auth.logout();
  }
}
