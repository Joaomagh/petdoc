import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-brand',
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <a [routerLink]="link()" class="group flex items-center gap-2.5" aria-label="PetDoc - página inicial">
      <img src="assets/img/logo.webp" alt="" width="40" height="40" class="size-10 rounded-xl ring-1 ring-brand-900/10 transition group-hover:rotate-[-6deg]" />
      <span class="leading-tight">
        <span class="block text-lg font-extrabold tracking-tight" [class]="claro() ? 'text-white' : 'text-ink'">Pet<span class="text-brand-600" [class.text-brand-300]="claro()">Doc</span></span>
        @if (comSlogan()) {
          <span class="block text-[11px] font-medium" [class]="claro() ? 'text-white/70' : 'text-muted'">Carteira de vacinação pet</span>
        }
      </span>
    </a>
  `,
})
export class Brand {
  readonly link = input('/');
  readonly comSlogan = input(true);
  readonly claro = input(false);
}
