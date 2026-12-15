import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  it('cria o componente raiz com o host de toasts e o diálogo de confirmação', async () => {
    await TestBed.configureTestingModule({ imports: [App], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('app-toast-host')).toBeTruthy();
    expect(el.querySelector('app-confirm-dialog')).toBeTruthy();
  });
});
