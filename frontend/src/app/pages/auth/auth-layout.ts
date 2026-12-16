import { ChangeDetectionStrategy, Component, DestroyRef, inject, input, signal } from '@angular/core';
import { Brand } from '../../layout/brand';

/** Layout das telas de autenticação: formulário à esquerda, fotos e depoimento à direita. */
@Component({
  selector: 'app-auth-layout',
  imports: [Brand],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="grid min-h-dvh lg:grid-cols-2">
      <section class="flex flex-col px-5 py-8 sm:px-10 lg:px-16">
        <app-brand />
        <div class="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-10">
          <div class="animate-fade-up">
            <h1 class="text-3xl font-extrabold tracking-tight">{{ titulo() }}</h1>
            <p class="mt-2 text-muted">{{ subtitulo() }}</p>
            <div class="mt-8"><ng-content /></div>
          </div>
        </div>
      </section>

      <aside class="relative hidden overflow-hidden bg-brand-900 lg:block">
        @for (foto of fotos; track foto.src; let i = $index) {
          <img [src]="foto.src" [alt]="foto.alt" class="absolute inset-0 size-full object-cover transition-opacity duration-1000"
            [class.opacity-0]="i !== atual()" />
        }
        <div class="absolute inset-0 bg-gradient-to-t from-brand-950/90 via-brand-950/20 to-transparent"></div>
        <div class="absolute inset-x-0 bottom-0 p-12 text-white">
          <p class="max-w-md text-2xl leading-snug font-semibold text-balance">
            “Antes eu vivia perdendo a carteirinha. Agora recebo o lembrete do reforço por e-mail e mostro o PDF direto do celular.”
          </p>
          <p class="mt-4 text-sm text-white/70">Tutora da Mel e do Thor</p>
          <div class="mt-8 flex gap-2">
            @for (foto of fotos; track foto.src; let i = $index) {
              <button type="button" class="h-1.5 rounded-full transition-all" [class]="i === atual() ? 'w-8 bg-white' : 'w-4 bg-white/40 hover:bg-white/70'"
                (click)="atual.set(i)" [attr.aria-label]="'Mostrar foto ' + (i + 1)"></button>
            }
          </div>
        </div>
      </aside>
    </div>
  `,
})
export class AuthLayout {
  readonly titulo = input.required<string>();
  readonly subtitulo = input('');

  protected readonly fotos = [
    { src: 'assets/img/vet.webp', alt: 'Cachorro no veterinário' },
    { src: 'assets/img/cat.webp', alt: 'Gato no colo do tutor' },
    { src: 'assets/img/dog.webp', alt: 'Tutor com seu cachorro' },
  ];
  protected readonly atual = signal(0);

  constructor() {
    const timer = setInterval(() => this.atual.update((i) => (i + 1) % this.fotos.length), 6000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer));
  }
}
