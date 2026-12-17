import { ChangeDetectionStrategy, Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import {
  LucideArrowLeft,
  LucideBarcode,
  LucideCalendarCheck,
  LucideChevronDown,
  LucideCircleCheck,
  LucideFileDown,
  LucideLoaderCircle,
  LucidePencil,
  LucidePlus,
  LucideSyringe,
  LucideTrash,
} from '@lucide/angular';
import { catchError, map, merge, of, startWith, Subject, switchMap } from 'rxjs';
import { ConfirmService } from '../../core/confirm.service';
import { descreverPrazo, formatarData } from '../../core/dates';
import { mensagemDeErro } from '../../core/errors';
import { PetDetalhes, Vacina, VacinaGrupo } from '../../core/models';
import { PetsService } from '../../core/pets.service';
import { ToastService } from '../../core/toast.service';
import { PetAvatar } from '../../shared/pet-avatar';
import { loteInformado, statusDaDose, statusDoGrupo } from '../../shared/vacina-status';
import { VacinaFormDialog, VacinaFormModo } from '../../shared/vacina-form-dialog';

type Estado = { tipo: 'carregando' } | { tipo: 'erro' } | { tipo: 'ok'; dados: PetDetalhes };

@Component({
  selector: 'app-pet-detail',
  imports: [
    RouterLink, PetAvatar, VacinaFormDialog,
    LucideArrowLeft, LucideFileDown, LucideLoaderCircle, LucidePlus, LucideSyringe,
    LucideCalendarCheck, LucideBarcode, LucidePencil, LucideTrash, LucideChevronDown, LucideCircleCheck,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './pet-detail.html',
})
export class PetDetail {
  private readonly pets = inject(PetsService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  /** Vem da rota /pets/:id (withComponentInputBinding). */
  readonly id = input.required({ transform: numberAttribute });

  private readonly recarregar$ = new Subject<void>();

  protected readonly estado = toSignal(
    toObservable(this.id).pipe(
      switchMap((id) =>
        merge(of(true), this.recarregar$.pipe(map(() => false))).pipe(
          switchMap((primeiraCarga) => {
            const requisicao = this.pets.detalhes(id).pipe(
              map((dados): Estado => ({ tipo: 'ok', dados })),
              catchError(() => of<Estado>({ tipo: 'erro' })),
            );
            // Só mostra o esqueleto na primeira carga; recargas atualizam no lugar.
            return primeiraCarga ? requisicao.pipe(startWith<Estado>({ tipo: 'carregando' })) : requisicao;
          }),
        ),
      ),
    ),
    { initialValue: { tipo: 'carregando' } as Estado },
  );

  protected readonly dados = computed(() => {
    const e = this.estado();
    return e.tipo === 'ok' ? e.dados : null;
  });

  protected readonly resumo = computed(() => {
    const grupos = this.dados()?.vacinaGroups ?? [];
    return {
      doses: this.dados()?.vacinas.length ?? 0,
      vacinas: grupos.length,
      atrasadas: grupos.filter((g) => g.statusGrupo === 'REFORCO_ATRASADO' || g.statusGrupo === 'REGISTRAR_HOJE').length,
      agendadas: grupos.filter((g) => g.statusGrupo === 'REFORCO_AGENDADO').length,
    };
  });

  protected readonly expandidos = signal<Record<string, boolean>>({});
  protected readonly modoForm = signal<VacinaFormModo | null>(null);
  protected readonly gerandoPdf = signal(false);

  protected readonly formatarData = formatarData;
  protected readonly descreverPrazo = descreverPrazo;
  protected readonly statusDoGrupo = statusDoGrupo;
  protected readonly statusDaDose = statusDaDose;
  protected readonly loteInformado = loteInformado;

  /** Carimbo da carteirinha: mesma cor do status, no estilo de tinta. */
  protected carimbo(status: VacinaGrupo['statusGrupo']): string {
    // Nomes literais: o Tailwind só gera as classes que encontra escritas no código.
    switch (status) {
      case 'REFORCO_ATRASADO': return 'carimbo-danger';
      case 'REGISTRAR_HOJE': return 'carimbo-warning';
      case 'REFORCO_AGENDADO': return 'carimbo-info';
      case 'HISTORICO_EM_DIA': return 'carimbo-success';
      default: return 'carimbo-neutral';
    }
  }

  /** Dose mais recente do grupo, para preencher a linha da carteirinha. */
  protected ultimaDose(grupo: VacinaGrupo): Vacina | null {
    if (grupo.proximaDose) return grupo.proximaDose;
    return [...grupo.doses].sort((a, b) => b.dataAplicacao.localeCompare(a.dataAplicacao))[0] ?? null;
  }

  /** Inclinação de cada etiqueta, alternada, como se colada à mão. */
  protected inclinacao(indice: number): string {
    return ['-1.2deg', '0.8deg', '-0.4deg', '1.1deg'][indice % 4];
  }

  protected numeroRegistro(id: number): string {
    return String(id).padStart(6, '0');
  }

  /** Doses além da que aparece na linha principal (a mais recente). */
  protected dosesAnteriores(grupo: VacinaGrupo): Vacina[] {
    const ultima = this.ultimaDose(grupo);
    return ultima ? grupo.doses.filter((d) => d.id !== ultima.id) : grupo.doses;
  }

  protected alternar(chave: string): void {
    this.expandidos.update((atual) => ({ ...atual, [chave]: !atual[chave] }));
  }

  protected aoSalvar(): void {
    this.modoForm.set(null);
    this.recarregar$.next();
  }

  protected async excluir(vacina: Vacina): Promise<void> {
    const ok = await this.confirm.ask({
      titulo: 'Excluir este registro?',
      mensagem: `A dose de "${vacina.nomeVacina}" aplicada em ${formatarData(vacina.dataAplicacao)} será removida do histórico.`,
      confirmar: 'Excluir',
      perigo: true,
    });
    if (!ok) return;
    this.pets.excluirVacina(this.id(), vacina.id).subscribe({
      next: () => {
        this.toast.success('Registro excluído.');
        this.recarregar$.next();
      },
      error: (erro) => this.toast.error(mensagemDeErro(erro, 'Não foi possível excluir a vacina.')),
    });
  }

  protected baixarCarteira(): void {
    const pet = this.dados()?.pet;
    if (!pet) return;
    this.gerandoPdf.set(true);
    this.pets.carteiraDigital(pet.id).subscribe({
      next: (pdf) => {
        const url = URL.createObjectURL(pdf);
        const link = document.createElement('a');
        link.href = url;
        link.download = `carteira-${pet.nome.toLowerCase().normalize('NFD').replace(/[^a-z0-9]+/g, '-')}.pdf`;
        link.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
        this.gerandoPdf.set(false);
        this.toast.success('Carteira digital gerada!');
      },
      error: () => {
        this.gerandoPdf.set(false);
        this.toast.error('Não foi possível gerar a carteira digital.');
      },
    });
  }
}
