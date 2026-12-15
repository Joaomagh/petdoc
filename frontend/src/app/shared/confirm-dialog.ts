import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { LucideTriangleExclamationPoint } from '@lucide/angular';
import { ConfirmService } from '../core/confirm.service';
import { Modal } from './modal';

@Component({
  selector: 'app-confirm-dialog',
  imports: [Modal, LucideTriangleExclamationPoint],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @let estado = confirm.atual();
    <app-modal [aberto]="!!estado" [titulo]="estado?.titulo ?? ''" largura="sm:max-w-md" (fechado)="confirm.responder(false)">
      <span
        modal-icon
        class="grid size-10 shrink-0 place-items-center rounded-full"
        [class]="estado?.perigo ? 'bg-rose-50 text-rose-600' : 'bg-brand-50 text-brand-600'"
      >
        <svg lucideTriangleExclamationPoint [size]="20"></svg>
      </span>
      <p class="text-sm leading-relaxed text-muted">{{ estado?.mensagem }}</p>
      <div class="mt-6 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
        <button type="button" class="btn-secondary" (click)="confirm.responder(false)">
          {{ estado?.cancelar ?? 'Cancelar' }}
        </button>
        <button
          type="button"
          [class]="estado?.perigo ? 'btn-danger' : 'btn-primary'"
          (click)="confirm.responder(true)"
        >
          {{ estado?.confirmar ?? 'Confirmar' }}
        </button>
      </div>
    </app-modal>
  `,
})
export class ConfirmDialog {
  protected readonly confirm = inject(ConfirmService);
}
