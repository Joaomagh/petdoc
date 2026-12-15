import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Help } from './help';

describe('Help', () => {
  it('filtra as perguntas pelo texto digitado', async () => {
    await TestBed.configureTestingModule({ imports: [Help], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(Help);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    const total = el.querySelectorAll('[aria-expanded]').length;

    const busca = el.querySelector<HTMLInputElement>('input[type=search]')!;
    busca.value = 'reforço';
    busca.dispatchEvent(new Event('input'));
    await fixture.whenStable();

    const filtradas = el.querySelectorAll('[aria-expanded]').length;
    expect(filtradas).toBeGreaterThan(0);
    expect(filtradas).toBeLessThan(total);
  });
});
