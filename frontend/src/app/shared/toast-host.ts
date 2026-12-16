import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { LucideCircleCheck, LucideInfo, LucideTriangleExclamationPoint, LucideX } from '@lucide/angular';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-toast-host',
  imports: [LucideCircleCheck, LucideInfo, LucideTriangleExclamationPoint, LucideX],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div
      class="pointer-events-none fixed inset-x-0 top-3 z-[60] flex flex-col items-center gap-2 px-3 sm:top-5 sm:right-5 sm:left-auto sm:items-end"
      aria-live="polite"
    >
      @for (toast of toasts.toasts(); track toast.id) {
        <div
          class="animate-fade-up pointer-events-auto flex w-full max-w-sm items-start gap-3 rounded-xl bg-white p-3.5 pr-2 shadow-lift ring-1 ring-slate-900/5"
          role="status"
        >
          @switch (toast.tipo) {
            @case ('success') {
              <span class="grid size-8 shrink-0 place-items-center rounded-full bg-brand-50 text-brand-600">
                <svg lucideCircleCheck [size]="18"></svg>
              </span>
            }
            @case ('error') {
              <span class="grid size-8 shrink-0 place-items-center rounded-full bg-rose-50 text-rose-600">
                <svg lucideTriangleExclamationPoint [size]="18"></svg>
              </span>
            }
            @default {
              <span class="grid size-8 shrink-0 place-items-center rounded-full bg-sky-50 text-sky-600">
                <svg lucideInfo [size]="18"></svg>
              </span>
            }
          }
          <p class="flex-1 pt-1.5 text-sm font-medium text-ink">{{ toast.mensagem }}</p>
          <button type="button" class="btn-icon size-7" (click)="toasts.fechar(toast.id)" aria-label="Fechar aviso">
            <svg lucideX [size]="16"></svg>
          </button>
        </div>
      }
    </div>
  `,
})
export class ToastHost {
  protected readonly toasts = inject(ToastService);
}
