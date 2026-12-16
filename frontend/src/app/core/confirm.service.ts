import { Injectable, signal } from '@angular/core';

export interface ConfirmOptions {
  titulo: string;
  mensagem: string;
  confirmar?: string;
  cancelar?: string;
  perigo?: boolean;
}

interface ConfirmState extends ConfirmOptions {
  resolver: (ok: boolean) => void;
}

/** Diálogo de confirmação baseado em Promise: `if (await confirm.ask({...})) { ... }`. */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly atual = signal<ConfirmState | null>(null);

  ask(opcoes: ConfirmOptions): Promise<boolean> {
    this.atual()?.resolver(false);
    return new Promise((resolver) => this.atual.set({ ...opcoes, resolver }));
  }

  responder(ok: boolean): void {
    const estado = this.atual();
    this.atual.set(null);
    estado?.resolver(ok);
  }
}
