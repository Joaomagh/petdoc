import { Directive, ElementRef, afterNextRender, inject } from '@angular/core';

/** Foca o elemento assim que ele é renderizado (útil dentro de modais). */
@Directive({ selector: '[appAutofocus]' })
export class AutofocusDirective {
  constructor() {
    const el = inject<ElementRef<HTMLElement>>(ElementRef);
    afterNextRender(() => el.nativeElement.focus({ preventScroll: true }));
  }
}
