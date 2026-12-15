import { HttpErrorResponse } from '@angular/common/http';
import { mensagemDeErro } from './errors';

describe('mensagemDeErro', () => {
  it('prioriza os detalhes de validação vindos da API', () => {
    const erro = new HttpErrorResponse({ status: 400, error: { mensagem: 'Erro', detalhes: ['Nome é obrigatório', 'Data inválida'] } });
    expect(mensagemDeErro(erro)).toBe('Nome é obrigatório • Data inválida');
  });

  it('usa a mensagem da API quando não há detalhes', () => {
    const erro = new HttpErrorResponse({ status: 400, error: { mensagem: 'E-mail já cadastrado' } });
    expect(mensagemDeErro(erro)).toBe('E-mail já cadastrado');
  });

  it('identifica falha de conexão e cai no texto padrão nos demais casos', () => {
    expect(mensagemDeErro(new HttpErrorResponse({ status: 0 }))).toContain('conectar');
    expect(mensagemDeErro(new Error('x'), 'Padrão')).toBe('Padrão');
  });
});
