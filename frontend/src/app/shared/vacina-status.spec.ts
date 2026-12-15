import { Vacina } from '../core/models';
import { statusDaDose, statusDoGrupo } from './vacina-status';

const base: Vacina = {
  id: 1, nomeVacina: 'V10', dataAplicacao: '2025-01-01', dataReforco: null, dataConclusaoReforco: null,
  lote: null, vacinaModeloId: 1, nomeCustomizado: null, statusReforco: 'SEM_REFORCO', podeConcluirReforco: false,
};

describe('vacina-status', () => {
  it('mapeia o status do grupo para rótulo e cor', () => {
    expect(statusDoGrupo('REFORCO_ATRASADO')).toEqual({ label: 'Reforço atrasado', classe: 'badge-danger' });
    expect(statusDoGrupo('HISTORICO_EM_DIA').classe).toBe('badge-success');
    expect(statusDoGrupo(undefined).label).toBe('Sem pendências');
  });

  it('classifica cada dose', () => {
    expect(statusDaDose(base).label).toBe('Dose única');
    expect(statusDaDose({ ...base, statusReforco: 'CONCLUIDO' }).classe).toBe('badge-success');
    expect(statusDaDose({ ...base, statusReforco: 'PENDENTE', dataReforco: '2000-01-01' }).label).toBe('Reforço atrasado');
    expect(statusDaDose({ ...base, statusReforco: 'PENDENTE', dataReforco: '2999-01-01' }).label).toBe('Reforço agendado');
  });
});
