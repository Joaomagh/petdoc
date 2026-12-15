import { ChangeDetectionStrategy, Component, DOCUMENT, effect, inject, input, output } from '@angular/core';
import { LucideX } from '@lucide/angular';

let contador = 0;

@Component({
  selector: 'app-modal',
  imports: [LucideX],
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: { '(document:keydown.escape)': 'aberto() && fechar()' },
  template: `
    @if (aberto()) {
      <div
        class="fixed inset-0 z-50 flex items-end justify-center sm:items-center sm:p-4"
        role="dialog"
        aria-modal="true"
        [attr.aria-labelledby]="tituloId"
      >
        <div class="absolute inset-0 bg-slate-900/45 backdrop-blur-[2px]" (click)="fechar()"></div>
        <div
          class="animate-pop relative flex max-h-[94dvh] w-full flex-col overflow-hidden rounded-t-3xl bg-white shadow-lift sm:rounded-2xl"
          [class]="largura()"
        >
          <header class="flex items-start gap-3 border-b border-slate-100 px-6 pt-5 pb-4">
            <ng-content select="[modal-icon]" />
            <div class="min-w-0 flex-1">
              <h2 [id]="tituloId" class="text-lg font-bold text-ink">{{ titulo() }}</h2>
              @if (subtitulo()) {
                <p class="mt-0.5 text-sm text-muted">{{ subtitulo() }}</p>
              }
            </div>
            <button type="button" class="btn-icon -mt-1 -mr-2" (click)="fechar()" aria-label="Fechar">
              <svg lucideX [size]="20"></svg>
            </button>
          </header>
          <div class="overflow-y-auto px-6 py-5">
            <ng-content />
          </div>
        </div>
      </div>
    }
  `,
})
export class Modal {
  readonly aberto = input(false);
  readonly titulo = input.required<string>();
  readonly subtitulo = input<string>();
  readonly largura = input('sm:max-w-lg');
  readonly fechado = output<void>();

  protected readonly tituloId = `modal-titulo-${++contador}`;

  constructor() {
    const documento = inject(DOCUMENT);
    effect(() => {
      documento.body.style.overflow = this.aberto() ? 'hidden' : '';
    });
  }

  fechar(): void {
    this.fechado.emit();
  }
}
