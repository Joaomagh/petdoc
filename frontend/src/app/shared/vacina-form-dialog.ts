import { ChangeDetectionStrategy, Component, computed, effect, inject, input, output, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LucideInfo, LucideLoaderCircle, LucideSave, LucideSyringe } from '@lucide/angular';
import { formatarData, hojeIso, parseIso } from '../core/dates';
import { mensagemDeErro } from '../core/errors';
import { Vacina, VacinaModelo, VacinaPayload } from '../core/models';
import { PetsService } from '../core/pets.service';
import { ToastService } from '../core/toast.service';
import { AutofocusDirective } from './autofocus.directive';
import { Modal } from './modal';
import { loteInformado } from './vacina-status';

/** Como o formulário foi aberto: nova vacina, edição de uma dose ou registro do reforço de uma dose. */
export type VacinaFormModo =
  | { tipo: 'nova' }
  | { tipo: 'editar'; vacina: Vacina }
  | { tipo: 'reforco'; vacina: Vacina };

const OUTRA = 'outra';

function somarDias(iso: string, dias: number): string {
  const data = parseIso(iso) ?? new Date();
  data.setDate(data.getDate() + dias);
  return new Date(data.getTime() - data.getTimezoneOffset() * 60_000).toISOString().slice(0, 10);
}

@Component({
  selector: 'app-vacina-form-dialog',
  imports: [Modal, ReactiveFormsModule, AutofocusDirective, LucideSyringe, LucideSave, LucideLoaderCircle, LucideInfo],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-modal [aberto]="aberto()" [titulo]="titulo()" [subtitulo]="petNome() ? 'Pet: ' + petNome() : undefined" (fechado)="fechado.emit()">
      <span modal-icon class="grid size-10 shrink-0 place-items-center rounded-xl bg-brand-50 text-brand-600">
        <svg lucideSyringe [size]="20"></svg>
      </span>

      @if (modo().tipo === 'reforco') {
        <div class="mb-5 flex gap-3 rounded-xl bg-brand-50 p-3.5 text-sm text-brand-800">
          <svg lucideInfo [size]="18" class="mt-0.5 shrink-0"></svg>
          <p>Registre a nova dose aplicada. Ela conclui o reforço previsto para {{ dataReforcoOrigem() }}.</p>
        </div>
      }

      <form [formGroup]="form" (ngSubmit)="salvar()" novalidate class="space-y-5">
        <div>
          <label class="label" for="vac-modelo">Vacina</label>
          <select id="vac-modelo" class="input" formControlName="modelo" [class.input-invalid]="invalido('modelo')" appAutofocus>
            <option value="" disabled>{{ carregandoModelos() ? 'Carregando catálogo...' : 'Selecione a vacina' }}</option>
            @for (grupo of modelosPorTipo(); track grupo.tipo) {
              <optgroup [label]="grupo.tipo">
                @for (modelo of grupo.itens; track modelo.id) {
                  <option [value]="'' + modelo.id">{{ modelo.nome }}</option>
                }
              </optgroup>
            }
            <option [value]="OUTRA">Outra (digitar nome)</option>
          </select>
          @if (invalido('modelo')) { <p class="field-error">Selecione uma vacina.</p> }
          @if (descricaoSelecionada(); as descricao) { <p class="hint">{{ descricao }}</p> }
        </div>

        @if (valorModelo() === OUTRA) {
          <div>
            <label class="label" for="vac-nome">Nome da vacina</label>
            <input id="vac-nome" class="input" formControlName="nomeCustomizado" placeholder="Ex.: Vacina contra Leishmaniose" maxlength="100"
              [class.input-invalid]="invalido('nomeCustomizado')" />
            @if (invalido('nomeCustomizado')) { <p class="field-error">Informe o nome da vacina.</p> }
          </div>
        }

        <div class="grid gap-5 sm:grid-cols-2">
          <div>
            <label class="label" for="vac-aplicacao">Data de aplicação</label>
            <input id="vac-aplicacao" type="date" class="input" formControlName="dataAplicacao" [max]="hoje"
              [class.input-invalid]="invalido('dataAplicacao')" />
            @if (invalido('dataAplicacao')) { <p class="field-error">Informe uma data até hoje.</p> }
          </div>
          <div>
            <label class="label" for="vac-reforco">Próximo reforço <span class="font-normal text-muted">(opcional)</span></label>
            <input id="vac-reforco" type="date" class="input" formControlName="dataReforco" [min]="form.controls.dataAplicacao.value || hoje"
              [class.input-invalid]="invalido('dataReforco')" />
            @if (invalido('dataReforco')) { <p class="field-error">Precisa ser depois da aplicação.</p> }
          </div>
        </div>

        <div class="-mt-2 flex flex-wrap items-center gap-2">
          <span class="text-xs text-muted">Reforço em:</span>
          @for (atalho of atalhosReforco; track atalho.dias) {
            <button type="button" class="badge-neutral cursor-pointer transition hover:bg-brand-50 hover:text-brand-700" (click)="definirReforco(atalho.dias)">
              {{ atalho.label }}
            </button>
          }
          @if (form.controls.dataReforco.value) {
            <button type="button" class="text-xs font-medium text-muted underline-offset-2 hover:underline" (click)="form.patchValue({ dataReforco: '' })">limpar</button>
          }
        </div>

        <div>
          <label class="label" for="vac-lote">Lote <span class="font-normal text-muted">(opcional)</span></label>
          <input id="vac-lote" class="input" formControlName="lote" placeholder="Ex.: L12345-2026" maxlength="50" />
          <p class="hint">Está na etiqueta colada na carteirinha física.</p>
        </div>

        <div class="flex flex-col-reverse gap-2 pt-2 sm:flex-row sm:justify-end">
          <button type="button" class="btn-secondary" (click)="fechado.emit()">Cancelar</button>
          <button type="submit" class="btn-primary" [disabled]="salvando()">
            @if (salvando()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Salvando... }
            @else { <svg lucideSave [size]="18"></svg> {{ textoBotao() }} }
          </button>
        </div>
      </form>
    </app-modal>
  `,
})
export class VacinaFormDialog {
  private readonly fb = inject(FormBuilder);
  private readonly pets = inject(PetsService);
  private readonly toast = inject(ToastService);

  readonly aberto = input(false);
  readonly petId = input<number | null>(null);
  readonly petNome = input<string>('');
  readonly modo = input<VacinaFormModo>({ tipo: 'nova' });
  readonly salvo = output<void>();
  readonly fechado = output<void>();

  protected readonly OUTRA = OUTRA;
  protected readonly hoje = hojeIso();
  protected readonly atalhosReforco = [
    { label: '21 dias', dias: 21 },
    { label: '30 dias', dias: 30 },
    { label: '6 meses', dias: 182 },
    { label: '1 ano', dias: 365 },
  ];

  protected readonly modelos = signal<VacinaModelo[]>([]);
  protected readonly carregandoModelos = signal(false);
  protected readonly salvando = signal(false);
  private modelosDoPet: number | null = null;

  protected readonly form = this.fb.nonNullable.group({
    modelo: ['', Validators.required],
    nomeCustomizado: [''],
    dataAplicacao: ['', Validators.required],
    dataReforco: [''],
    lote: [''],
  });

  protected readonly valorModelo = toSignal(this.form.controls.modelo.valueChanges, { initialValue: '' });

  protected readonly modelosPorTipo = computed(() => {
    const grupos = new Map<string, VacinaModelo[]>();
    for (const modelo of this.modelos()) {
      const tipo = modelo.tipo || 'Outras';
      grupos.set(tipo, [...(grupos.get(tipo) ?? []), modelo]);
    }
    return [...grupos.entries()].map(([tipo, itens]) => ({ tipo, itens }));
  });

  protected readonly descricaoSelecionada = computed(
    () => this.modelos().find((m) => String(m.id) === this.valorModelo())?.descricao ?? null,
  );

  protected readonly titulo = computed(() => {
    switch (this.modo().tipo) {
      case 'editar': return 'Editar vacina';
      case 'reforco': return 'Registrar reforço';
      default: return 'Adicionar vacina';
    }
  });

  protected readonly textoBotao = computed(() => {
    switch (this.modo().tipo) {
      case 'editar': return 'Salvar alterações';
      case 'reforco': return 'Registrar dose';
      default: return 'Salvar vacina';
    }
  });

  protected readonly dataReforcoOrigem = computed(() => {
    const modo = this.modo();
    return modo.tipo === 'reforco' ? formatarData(modo.vacina.dataReforco) : '';
  });

  constructor() {
    effect(() => {
      if (!this.aberto()) return;
      this.preencher(this.modo());
      this.carregarModelos(this.petId());
    });
  }

  protected invalido(campo: keyof typeof this.form.controls): boolean {
    const controle = this.form.controls[campo];
    return controle.invalid && (controle.touched || controle.dirty);
  }

  protected definirReforco(dias: number): void {
    const base = this.form.controls.dataAplicacao.value || this.hoje;
    this.form.patchValue({ dataReforco: somarDias(base, dias) });
  }

  protected salvar(): void {
    const valor = this.form.getRawValue();
    const c = this.form.controls;
    c.nomeCustomizado.setErrors(valor.modelo === OUTRA && !valor.nomeCustomizado.trim() ? { required: true } : null);
    c.dataAplicacao.setErrors(!valor.dataAplicacao ? { required: true } : valor.dataAplicacao > this.hoje ? { futuro: true } : null);
    c.dataReforco.setErrors(valor.dataReforco && valor.dataReforco <= valor.dataAplicacao ? { ordem: true } : null);

    const petId = this.petId();
    if (this.form.invalid || petId === null) {
      this.form.markAllAsTouched();
      return;
    }

    const outra = valor.modelo === OUTRA;
    const payload: VacinaPayload = {
      vacinaModeloId: outra ? null : Number(valor.modelo),
      nomeCustomizado: outra ? valor.nomeCustomizado.trim() : null,
      dataAplicacao: valor.dataAplicacao,
      dataReforco: valor.dataReforco || null,
      lote: valor.lote.trim() || null,
    };

    const modo = this.modo();
    const requisicao =
      modo.tipo === 'editar'
        ? this.pets.atualizarVacina(petId, modo.vacina.id, payload)
        : this.pets.criarVacina(petId, payload);

    this.salvando.set(true);
    requisicao.subscribe({
      next: (res) => {
        this.salvando.set(false);
        this.toast.success(modo.tipo === 'reforco' ? 'Reforço registrado!' : res.mensagem || 'Vacina salva!');
        this.salvo.emit();
      },
      error: (erro) => {
        this.salvando.set(false);
        this.toast.error(mensagemDeErro(erro, 'Não foi possível salvar a vacina.'));
      },
    });
  }

  private preencher(modo: VacinaFormModo): void {
    const vacina = modo.tipo === 'nova' ? null : modo.vacina;
    const modelo = vacina ? (vacina.vacinaModeloId ? String(vacina.vacinaModeloId) : OUTRA) : '';
    this.form.reset({
      modelo,
      nomeCustomizado: vacina?.nomeCustomizado ?? '',
      dataAplicacao: modo.tipo === 'editar' ? modo.vacina.dataAplicacao : modo.tipo === 'reforco' ? this.hoje : '',
      dataReforco: modo.tipo === 'editar' ? (modo.vacina.dataReforco ?? '') : '',
      lote: modo.tipo === 'editar' ? (loteInformado(modo.vacina.lote) ?? '') : '',
    });
  }

  private carregarModelos(petId: number | null): void {
    if (petId === null || this.modelosDoPet === petId) return;
    this.carregandoModelos.set(true);
    this.pets.vacinasModelo(petId).subscribe({
      next: (lista) => {
        this.modelos.set(lista);
        this.modelosDoPet = petId;
        this.carregandoModelos.set(false);
      },
      error: () => this.carregandoModelos.set(false),
    });
  }
}
