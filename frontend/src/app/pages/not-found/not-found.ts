import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideArrowLeft } from '@lucide/angular';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, LucideArrowLeft],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="grid min-h-dvh place-items-center px-6 text-center">
      <div class="animate-fade-up">
        <img src="assets/img/logo.webp" alt="" class="mx-auto size-28 rounded-3xl shadow-soft" />
        <p class="mt-8 text-sm font-bold tracking-wider text-brand-600 uppercase">Erro 404</p>
        <h1 class="mt-2 text-3xl font-extrabold tracking-tight sm:text-4xl">Essa página fugiu do quintal</h1>
        <p class="mt-3 text-muted">O endereço que você tentou acessar não existe.</p>
        <a routerLink="/" class="btn-primary mt-8"><svg lucideArrowLeft [size]="18"></svg> Voltar ao início</a>
      </div>
    </div>
  `,
})
export class NotFound {}
