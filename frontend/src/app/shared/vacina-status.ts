import { StatusGrupo, Vacina } from '../core/models';
import { diasAte } from '../core/dates';

export interface StatusMeta {
  label: string;
  classe: string;
}

export function statusDoGrupo(status: StatusGrupo | null | undefined): StatusMeta {
  switch (status) {
    case 'REFORCO_ATRASADO':
      return { label: 'Reforço atrasado', classe: 'badge-danger' };
    case 'REGISTRAR_HOJE':
      return { label: 'Reforço é hoje', classe: 'badge-warning' };
    case 'REFORCO_AGENDADO':
      return { label: 'Reforço agendado', classe: 'badge-info' };
    case 'HISTORICO_EM_DIA':
      return { label: 'Em dia', classe: 'badge-success' };
    default:
      return { label: 'Sem pendências', classe: 'badge-neutral' };
  }
}

/** O backend grava "Não Informado" quando o lote fica em branco: na tela isso é lote vazio. */
export function loteInformado(lote: string | null | undefined): string | null {
  const valor = lote?.trim();
  if (!valor || valor.localeCompare('não informado', 'pt-BR', { sensitivity: 'base' }) === 0) return null;
  return valor;
}

export function statusDaDose(vacina: Vacina): StatusMeta {
  if (vacina.statusReforco === 'CONCLUIDO') return { label: 'Reforço concluído', classe: 'badge-success' };
  if (vacina.statusReforco === 'PENDENTE') {
    const dias = diasAte(vacina.dataReforco) ?? 0;
    if (dias < 0) return { label: 'Reforço atrasado', classe: 'badge-danger' };
    if (dias === 0) return { label: 'Reforço é hoje', classe: 'badge-warning' };
    return { label: 'Reforço agendado', classe: 'badge-info' };
  }
  return { label: 'Dose única', classe: 'badge-neutral' };
}
