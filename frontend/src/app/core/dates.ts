/** Utilitários de data trabalhando com LocalDate do Java (formato ISO yyyy-MM-dd), sem fuso horário. */

export function hojeIso(): string {
  const agora = new Date();
  const local = new Date(agora.getTime() - agora.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 10);
}

export function parseIso(data: string | null | undefined): Date | null {
  if (!data) return null;
  const [ano, mes, dia] = data.split('-').map(Number);
  return new Date(ano, mes - 1, dia);
}

export function formatarData(data: string | null | undefined, vazio = '—'): string {
  const d = parseIso(data);
  return d ? d.toLocaleDateString('pt-BR') : vazio;
}

export function formatarDataLonga(data: string | null | undefined): string {
  const d = parseIso(data);
  return d ? d.toLocaleDateString('pt-BR', { day: '2-digit', month: 'short', year: 'numeric' }).replace('.', '') : '—';
}

/** Diferença em dias entre a data e hoje (negativo = passado). */
export function diasAte(data: string | null | undefined): number | null {
  const d = parseIso(data);
  if (!d) return null;
  const hoje = parseIso(hojeIso())!;
  return Math.round((d.getTime() - hoje.getTime()) / 86_400_000);
}

export function descreverPrazo(data: string | null | undefined): string {
  const dias = diasAte(data);
  if (dias === null) return '';
  if (dias === 0) return 'hoje';
  if (dias === 1) return 'amanhã';
  if (dias === -1) return 'ontem';
  return dias > 0 ? `em ${dias} dias` : `há ${Math.abs(dias)} dias`;
}
