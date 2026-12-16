/** Contratos da API REST do backend Spring Boot (espelham os DTOs Java). */

export type Especie = 'Cachorro' | 'Gato';

export interface Usuario {
  nome: string;
  email: string;
  /** Conta temporária do "Entrar como visitante". */
  demo?: boolean;
}

export interface LoginResponse {
  sucesso: boolean;
  mensagem: string;
  redirectUrl: string;
  usuario: Usuario;
}

export interface RegistroResponse {
  sucesso: boolean;
  mensagem: string;
  redirectUrl: string;
}

export interface ApiError {
  status?: number;
  erro?: string;
  mensagem?: string;
  detalhes?: string[] | null;
}

export interface PetResumo {
  id: number;
  nome: string;
  especie: Especie | string;
  raca: string | null;
  dataNascimento: string | null;
  idadeFormatada: string | null;
  totalVacinas: number;
  vacinasVencidas: number;
  vacinasProximas: number;
}

export interface DashboardKpis {
  totalPets: number;
  vacinasDadas: number;
  vacinasVencidas: number;
  visitasMarcadas: number;
}

export interface Dashboard {
  pets: PetResumo[];
  kpis: DashboardKpis;
  tutorNome: string;
}

export interface PetPayload {
  nome: string;
  especie: string;
  raca: string | null;
  dataNascimento: string;
}

export interface PetResponse {
  sucesso: boolean;
  mensagem: string;
  pet: PetResumo | null;
}

export interface Raca {
  name: string;
}

export type StatusReforco = 'PENDENTE' | 'CONCLUIDO' | 'SEM_REFORCO';

export type StatusGrupo =
  | 'REFORCO_ATRASADO'
  | 'REGISTRAR_HOJE'
  | 'REFORCO_AGENDADO'
  | 'HISTORICO_EM_DIA'
  | 'SEM_PENDENCIAS';

export interface Vacina {
  id: number;
  nomeVacina: string;
  dataAplicacao: string;
  dataReforco: string | null;
  dataConclusaoReforco: string | null;
  lote: string | null;
  vacinaModeloId: number | null;
  nomeCustomizado: string | null;
  statusReforco: StatusReforco;
  podeConcluirReforco: boolean;
}

export interface VacinaGrupo {
  key: string;
  nomeVacina: string;
  totalDoses: number;
  statusGrupo: StatusGrupo;
  proximaDose: Vacina | null;
  doses: Vacina[];
}

export interface PetInfo {
  id: number;
  nome: string;
  especie: string;
  raca: string | null;
  dataNascimento: string | null;
  idadeFormatada: string | null;
}

export interface PetDetalhes {
  pet: PetInfo;
  vacinas: Vacina[];
  vacinaGroups: VacinaGrupo[];
  tutorNome: string;
}

export interface VacinaModelo {
  id: number;
  nome: string;
  especie: string;
  tipo: string;
  descricao: string | null;
}

export interface VacinaPayload {
  vacinaModeloId: number | null;
  nomeCustomizado: string | null;
  dataAplicacao: string;
  dataReforco: string | null;
  lote: string | null;
}

export interface VacinaResponse {
  sucesso: boolean;
  mensagem: string;
  vacina: Vacina | null;
}

export interface PerfilResponse {
  sucesso: boolean;
  mensagem: string;
  dados: Usuario | null;
}
