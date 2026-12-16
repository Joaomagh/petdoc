import { descreverPrazo, diasAte, formatarData, hojeIso, parseIso } from './dates';

function isoComDeslocamento(dias: number): string {
  const d = parseIso(hojeIso())!;
  d.setDate(d.getDate() + dias);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

describe('dates', () => {
  it('interpreta LocalDate sem deslocar o dia por fuso horário', () => {
    const d = parseIso('2026-01-31')!;
    expect([d.getFullYear(), d.getMonth(), d.getDate()]).toEqual([2026, 0, 31]);
  });

  it('formata no padrão brasileiro e usa um marcador para vazio', () => {
    expect(formatarData('2026-03-05')).toBe('05/03/2026');
    expect(formatarData(null)).toBe('—');
    expect(formatarData(undefined, 'Não agendado')).toBe('Não agendado');
  });

  it('calcula dias até a data e descreve o prazo', () => {
    expect(diasAte(hojeIso())).toBe(0);
    expect(diasAte(isoComDeslocamento(10))).toBe(10);
    expect(descreverPrazo(hojeIso())).toBe('hoje');
    expect(descreverPrazo(isoComDeslocamento(1))).toBe('amanhã');
    expect(descreverPrazo(isoComDeslocamento(-3))).toBe('há 3 dias');
    expect(descreverPrazo(isoComDeslocamento(12))).toBe('em 12 dias');
  });
});
