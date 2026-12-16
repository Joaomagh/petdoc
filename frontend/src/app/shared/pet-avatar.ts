import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { LucideCat, LucideDog, LucidePawPrint } from '@lucide/angular';

/** Avatar do pet: ícone da espécie sobre um fundo com a cor da espécie. */
@Component({
  selector: 'app-pet-avatar',
  imports: [LucideDog, LucideCat, LucidePawPrint],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <span class="grid place-items-center rounded-2xl ring-1 ring-inset" [class]="estilo()" [style.width.px]="tamanho()" [style.height.px]="tamanho()">
      @switch (especie()) {
        @case ('Cachorro') { <svg lucideDog [size]="tamanho() * 0.5" [strokeWidth]="1.75"></svg> }
        @case ('Gato') { <svg lucideCat [size]="tamanho() * 0.5" [strokeWidth]="1.75"></svg> }
        @default { <svg lucidePawPrint [size]="tamanho() * 0.5" [strokeWidth]="1.75"></svg> }
      }
    </span>
  `,
})
export class PetAvatar {
  readonly especie = input<string | null>(null);
  readonly tamanho = input(48);

  protected readonly estilo = computed(() =>
    this.especie() === 'Gato'
      ? 'bg-violet-50 text-violet-600 ring-violet-600/10'
      : 'bg-sun-100 text-amber-700 ring-amber-600/15',
  );
}
