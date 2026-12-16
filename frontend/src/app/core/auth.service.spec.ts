import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let auth: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('guarda o usuário após o login e expõe o primeiro nome', () => {
    auth.login('ana@email.com', 'segredo123').subscribe();
    const req = http.expectOne('/api/auth/login');
    expect(req.request.body).toEqual({ email: 'ana@email.com', senha: 'segredo123' });
    req.flush({ sucesso: true, mensagem: 'ok', redirectUrl: '/dashboard', usuario: { nome: 'Ana Souza', email: 'ana@email.com' } });

    expect(auth.logado()).toBe(true);
    expect(auth.primeiroNome()).toBe('Ana');
  });

  it('compartilha uma única chamada de status entre verificações simultâneas', () => {
    const resultados: boolean[] = [];
    auth.verificarSessao().subscribe((ok) => resultados.push(ok));
    auth.verificarSessao().subscribe((ok) => resultados.push(ok));

    http.expectOne('/api/auth/status').flush({ usuario: { nome: 'Ana', email: 'ana@email.com' } });
    expect(resultados).toEqual([true, true]);
  });

  it('considera deslogado quando o status responde 401', () => {
    let resultado: boolean | undefined;
    auth.verificarSessao().subscribe((ok) => (resultado = ok));
    http.expectOne('/api/auth/status').flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(resultado).toBe(false);
    expect(auth.logado()).toBe(false);
  });

  it('entra como visitante e marca a sessão como demo', () => {
    auth.entrarComoDemo().subscribe();
    const req = http.expectOne('/api/auth/demo');
    expect(req.request.method).toBe('POST');
    expect(req.request.headers.get('X-Requested-With')).toBe('XMLHttpRequest');
    req.flush({
      sucesso: true,
      mensagem: 'ok',
      redirectUrl: '/dashboard',
      usuario: { nome: 'Visitante', email: 'visitante-1a2b3c4d@demo.petdoc.invalid', demo: true },
    });

    expect(auth.logado()).toBe(true);
    expect(auth.ehDemo()).toBe(true);
  });

  it('não marca como demo uma conta comum', () => {
    auth.login('ana@email.com', 'segredo123').subscribe();
    http.expectOne('/api/auth/login').flush({ usuario: { nome: 'Ana', email: 'ana@email.com', demo: false } });
    expect(auth.ehDemo()).toBe(false);
  });
});
