import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { ToastService } from '../core/toast.service';
import { DemoButton } from './demo-button';

describe('DemoButton', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [DemoButton],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function renderizar() {
    const fixture = TestBed.createComponent(DemoButton);
    fixture.detectChanges();
    const botao = fixture.nativeElement.querySelector('button') as HTMLButtonElement;
    return { fixture, botao };
  }

  it('cria a conta demo e abre o painel', async () => {
    const router = TestBed.inject(Router);
    const navegar = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    const { fixture, botao } = renderizar();

    botao.click();
    fixture.detectChanges();
    expect(botao.disabled).toBe(true);

    http.expectOne('/api/auth/demo').flush({ redirectUrl: '/dashboard', usuario: { nome: 'Visitante', email: 'v@x', demo: true } });
    expect(navegar).toHaveBeenCalledWith('/dashboard');
  });

  it('mostra o erro e libera o botão quando a demo está indisponível', async () => {
    const toast = TestBed.inject(ToastService);
    const erro = vi.spyOn(toast, 'error');
    const { fixture, botao } = renderizar();

    botao.click();
    http.expectOne('/api/auth/demo').flush(
      { mensagem: 'Muitas pessoas testando agora.' },
      { status: 503, statusText: 'Service Unavailable' },
    );
    fixture.detectChanges();

    expect(erro).toHaveBeenCalledWith('Muitas pessoas testando agora.');
    expect(botao.disabled).toBe(false);
  });
});
