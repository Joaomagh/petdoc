import { ChangeDetectionStrategy, Component, effect, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { LucideCat, LucideDog, LucideLoaderCircle, LucideSave } from '@lucide/angular';
import { hojeIso } from '../core/dates';
import { mensagemDeErro } from '../core/errors';
import { PetPayload, PetResumo } from '../core/models';
import { PetsService } from '../core/pets.service';
import { ToastService } from '../core/toast.service';
import { AutofocusDirective } from './autofocus.directive';
import { Modal } from './modal';

const OUTRA_RACA = '__outra__';

@Component({
  selector: 'app-pet-form-dialog',
  imports: [Modal, ReactiveFormsModule, AutofocusDirective, LucideDog, LucideCat, LucideSave, LucideLoaderCircle],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <app-modal
      [aberto]="aberto()"
      [titulo]="pet() ? 'Editar ' + pet()!.nome : 'Novo pet'"
      [subtitulo]="pet() ? 'Atualize os dados do seu pet.' : 'Conte um pouco sobre quem você vai cuidar.'"
      (fechado)="fechado.emit()"
    >
      <form [formGroup]="form" (ngSubmit)="salvar()" novalidate class="space-y-5">
        <div>
          <label class="label" for="pet-nome">Nome</label>
          <input id="pet-nome" class="input" formControlName="nome" placeholder="Ex.: Thor" maxlength="60" appAutofocus
            [class.input-invalid]="invalido('nome')" />
          @if (invalido('nome')) { <p class="field-error">Informe o nome do pet.</p> }
        </div>

        <fieldset>
          <legend class="label">Espécie</legend>
          <div class="grid grid-cols-2 gap-3">
            @for (opcao of especies; track opcao) {
              <label
                class="flex cursor-pointer items-center gap-3 rounded-xl p-3 ring-1 transition"
                [class]="form.controls.especie.value === opcao ? 'bg-brand-50 ring-2 ring-brand-500' : 'bg-white ring-slate-200 hover:ring-slate-300'"
              >
                <input type="radio" class="sr-only" formControlName="especie" [value]="opcao" (change)="aoTrocarEspecie()" />
                <span class="grid size-10 place-items-center rounded-lg" [class]="opcao === 'Gato' ? 'bg-violet-50 text-violet-600' : 'bg-sun-100 text-amber-700'">
                  @if (opcao === 'Gato') { <svg lucideCat [size]="22"></svg> } @else { <svg lucideDog [size]="22"></svg> }
                </span>
                <span class="text-sm font-semibold">{{ opcao }}</span>
              </label>
            }
          </div>
          @if (invalido('especie')) { <p class="field-error">Escolha a espécie.</p> }
        </fieldset>

        <div>
          <label class="label" for="pet-raca">Raça <span class="font-normal text-muted">(opcional)</span></label>
          <select id="pet-raca" class="input" formControlName="raca">
            <option value="">{{ carregandoRacas() ? 'Carregando raças...' : 'Sem raça definida (SRD)' }}</option>
            @for (raca of racas(); track raca) {
              <option [value]="raca">{{ raca }}</option>
            }
            <option [value]="OUTRA_RACA">Outra...</option>
          </select>
        </div>

        @if (form.controls.raca.value === OUTRA_RACA) {
          <div>
            <label class="label" for="pet-raca-custom">Qual raça?</label>
            <input id="pet-raca-custom" class="input" formControlName="racaCustomizada" placeholder="Digite a raça" maxlength="60"
              [class.input-invalid]="invalido('racaCustomizada')" appAutofocus />
            @if (invalido('racaCustomizada')) { <p class="field-error">Informe a raça.</p> }
          </div>
        }

        <div>
          <label class="label" for="pet-nascimento">Data de nascimento</label>
          <input id="pet-nascimento" type="date" class="input" formControlName="dataNascimento" [max]="hoje"
            [class.input-invalid]="invalido('dataNascimento')" />
          @if (invalido('dataNascimento')) { <p class="field-error">Informe uma data que não esteja no futuro.</p> }
          <p class="hint">Se não souber a data exata, use uma aproximada.</p>
        </div>

        <div class="flex flex-col-reverse gap-2 pt-2 sm:flex-row sm:justify-end">
          <button type="button" class="btn-secondary" (click)="fechado.emit()">Cancelar</button>
          <button type="submit" class="btn-primary" [disabled]="salvando()">
            @if (salvando()) { <svg lucideLoaderCircle [size]="18" class="animate-spin"></svg> Salvando... }
            @else { <svg lucideSave [size]="18"></svg> {{ pet() ? 'Salvar alterações' : 'Cadastrar pet' }} }
          </button>
        </div>
      </form>
    </app-modal>
  `,
})
export class PetFormDialog {
  private readonly fb = inject(FormBuilder);
  private readonly pets = inject(PetsService);
  private readonly toast = inject(ToastService);

  readonly aberto = input(false);
  readonly pet = input<PetResumo | null>(null);
  readonly salvo = output<void>();
  readonly fechado = output<void>();

  protected readonly OUTRA_RACA = OUTRA_RACA;
  protected readonly especies = ['Cachorro', 'Gato'];
  protected readonly hoje = hojeIso();
  protected readonly racas = signal<string[]>([]);
  protected readonly carregandoRacas = signal(false);
  protected readonly salvando = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(60)]],
    especie: ['', Validators.required],
    raca: [''],
    racaCustomizada: [''],
    dataNascimento: ['', Validators.required],
  });

  constructor() {
    effect(() => {
      if (this.aberto()) this.preencher(this.pet());
    });
  }

  protected invalido(campo: keyof typeof this.form.controls): boolean {
    const controle = this.form.controls[campo];
    return controle.invalid && (controle.touched || controle.dirty);
  }

  protected aoTrocarEspecie(): void {
    this.form.patchValue({ raca: '', racaCustomizada: '' });
    this.carregarRacas(this.form.controls.especie.value);
  }

  protected salvar(): void {
    const { racaCustomizada, raca, dataNascimento } = this.form.getRawValue();
    const ctrlCustom = this.form.controls.racaCustomizada;
    ctrlCustom.setErrors(raca === OUTRA_RACA && !racaCustomizada.trim() ? { required: true } : null);
    this.form.controls.dataNascimento.setErrors(
      dataNascimento && dataNascimento > this.hoje ? { futuro: true } : this.form.controls.dataNascimento.errors,
    );

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valor = this.form.getRawValue();
    const payload: PetPayload = {
      nome: valor.nome.trim(),
      especie: valor.especie,
      raca: valor.raca === OUTRA_RACA ? valor.racaCustomizada.trim() : valor.raca || null,
      dataNascimento: valor.dataNascimento,
    };

    const atual = this.pet();
    const requisicao = atual ? this.pets.atualizarPet(atual.id, payload) : this.pets.criarPet(payload);

    this.salvando.set(true);
    requisicao.subscribe({
      next: (res) => {
        this.salvando.set(false);
        this.toast.success(res.mensagem || 'Pet salvo!');
        this.salvo.emit();
      },
      error: (erro) => {
        this.salvando.set(false);
        this.toast.error(mensagemDeErro(erro, 'Não foi possível salvar o pet.'));
      },
    });
  }

  private preencher(pet: PetResumo | null): void {
    this.form.reset({
      nome: pet?.nome ?? '',
      especie: pet?.especie ?? '',
      raca: '',
      racaCustomizada: '',
      dataNascimento: pet?.dataNascimento ?? '',
    });
    this.racas.set([]);
    if (pet?.especie) this.carregarRacas(pet.especie, pet.raca);
  }

  private carregarRacas(especie: string, racaAtual?: string | null): void {
    if (!especie) return;
    this.carregandoRacas.set(true);
    this.pets.racas(especie).subscribe({
      next: (lista) => {
        this.racas.set(lista);
        this.carregandoRacas.set(false);
        if (racaAtual) {
          const conhecida = lista.includes(racaAtual);
          this.form.patchValue({
            raca: conhecida ? racaAtual : OUTRA_RACA,
            racaCustomizada: conhecida ? '' : racaAtual,
          });
        }
      },
      error: () => this.carregandoRacas.set(false),
    });
  }
}
