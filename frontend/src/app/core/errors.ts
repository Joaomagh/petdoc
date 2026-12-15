import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './models';

/** Extrai uma mensagem amigável de um erro HTTP vindo da API. */
export function mensagemDeErro(erro: unknown, padrao = 'Algo deu errado. Tente novamente.'): string {
  if (erro instanceof HttpErrorResponse) {
    if (erro.status === 0) return 'Não foi possível conectar ao servidor.';
    const corpo = erro.error as ApiError | null;
    if (corpo?.detalhes?.length) return corpo.detalhes.join(' • ');
    if (corpo?.mensagem) return corpo.mensagem;
  }
  return padrao;
}
