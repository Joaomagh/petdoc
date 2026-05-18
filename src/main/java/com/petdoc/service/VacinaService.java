package com.petdoc.service;

import com.petdoc.dto.api.pet.VacinaGrupoDTO;
import com.petdoc.dto.api.pet.VacinaInfoDTO;
import com.petdoc.dto.web.VacinaCadastroDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.model.VacinaModelo;
import com.petdoc.repository.VacinaRepository;
import com.petdoc.security.UsuarioLogadoService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class VacinaService {

    public static final String STATUS_REFORCO_PENDENTE = "PENDENTE";
    public static final String STATUS_REFORCO_CONCLUIDO = "CONCLUIDO";
    public static final String STATUS_REFORCO_SEM_REFORCO = "SEM_REFORCO";
    public static final String STATUS_GRUPO_REFORCO_ATRASADO = "REFORCO_ATRASADO";
    public static final String STATUS_GRUPO_REGISTRAR_HOJE = "REGISTRAR_HOJE";
    public static final String STATUS_GRUPO_REFORCO_AGENDADO = "REFORCO_AGENDADO";
    public static final String STATUS_GRUPO_HISTORICO_EM_DIA = "HISTORICO_EM_DIA";
    public static final String STATUS_GRUPO_SEM_PENDENCIAS = "SEM_PENDENCIAS";

    private final VacinaRepository vacinaRepository;
    private final PetService petService;
    private final UsuarioLogadoService usuarioLogadoService;
    private final VacinaModeloService vacinaModeloService;

    public VacinaService(VacinaRepository vacinaRepository,
                         PetService petService,
                         UsuarioLogadoService usuarioLogadoService,
                         VacinaModeloService vacinaModeloService) {
        this.vacinaRepository = vacinaRepository;
        this.petService = petService;
        this.usuarioLogadoService = usuarioLogadoService;
        this.vacinaModeloService = vacinaModeloService;
    }

    public long contarTotalVacinasPorTutor(Long tutorId) {
        return vacinaRepository.countByPetTutorId(tutorId);
    }

    public long contarVacinasVencidas(Long tutorId) {
        // A data de referência é hoje
        return vacinaRepository.countByPetTutorIdAndDataReforcoBefore(tutorId, LocalDate.now());
    }

    public long contarLembretesAtivos(Long tutorId) {
        // A data de referência é hoje
        return vacinaRepository.countByPetTutorIdAndDataReforcoGreaterThanEqual(tutorId, LocalDate.now());
    }

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método recebia VacinaCadastroDTO (DTO web legado) de formulários Thymeleaf.
     * Na arquitetura moderna (Vue.js + API REST), o cadastro usa:
     * PetApiController.adicionarVacina() que recebe VacinaCadastroRequestDTO (DTO da API)
     *
     * Mantido comentado para referência histórica.
     */
    /*
    @Transactional
    public void salvarVacina(Long petId, VacinaCadastroDTO dto) {
        Pet pet = petService.buscarPetPorId(petId);

        Vacina novaVacina = new Vacina();
        novaVacina.setNomeCustomizado(dto.nomeVacina());
        novaVacina.setDataAplicacao(dto.dataAplicacao());
        novaVacina.setDataReforco(dto.dataReforco());
        novaVacina.setPet(pet);

        vacinaRepository.save(novaVacina);
    }
    */

    @Transactional
    public Vacina salvarVacina(Vacina vacina) {
        return vacinaRepository.save(vacina);
    }

    @Transactional
    public Vacina criarVacina(Pet pet, Long vacinaModeloId, String nomeCustomizado,
                              LocalDate dataAplicacao, LocalDate dataReforco, String lote) {
        validarDatasVacina(dataAplicacao, dataReforco);

        Vacina vacina = new Vacina();
        vacina.setPet(pet);
        vacina.setDataAplicacao(dataAplicacao);
        vacina.setDataReforco(dataReforco);
        vacina.setLote(lote == null || lote.trim().isEmpty() ? "Não Informado" : lote);

        if (vacinaModeloId != null) {
            VacinaModelo modelo = vacinaModeloService.buscarPorId(vacinaModeloId);
            vacina.setVacinaModelo(modelo);
        } else if (nomeCustomizado != null && !nomeCustomizado.trim().isEmpty()) {
            vacina.setNomeCustomizado(nomeCustomizado);
        } else {
            throw new IllegalArgumentException("É necessário selecionar uma vacina do catálogo ou informar um nome customizado");
        }

        return vacinaRepository.save(vacina);
    }

    @Transactional
    public Vacina atualizarVacina(Long vacinaId, Long vacinaModeloId, String nomeCustomizado,
                                  LocalDate dataAplicacao, LocalDate dataReforco, String lote) {
        validarDatasVacina(dataAplicacao, dataReforco);

        Vacina vacina = buscarVacinaDoTutorLogado(vacinaId);

        vacina.setDataAplicacao(dataAplicacao);
        vacina.setDataReforco(dataReforco);
        vacina.setLote(lote == null || lote.trim().isEmpty() ? "Não Informado" : lote);

        if (vacinaModeloId != null) {
            VacinaModelo modelo = vacinaModeloService.buscarPorId(vacinaModeloId);
            vacina.setVacinaModelo(modelo);
            vacina.setNomeCustomizado(null); // Limpar nome customizado se usar modelo
        } else if (nomeCustomizado != null && !nomeCustomizado.trim().isEmpty()) {
            vacina.setNomeCustomizado(nomeCustomizado);
            vacina.setVacinaModelo(null); // Limpar modelo se usar nome customizado
        } else {
            throw new IllegalArgumentException("É necessário selecionar uma vacina do catálogo ou informar um nome customizado");
        }

        return vacinaRepository.save(vacina);
    }

    public List<Vacina> listarVacinasPorPet(Long petId) {
        petService.buscarPetPorId(petId);
        return vacinaRepository.findByPetIdOrderByDataAplicacaoDesc(petId);
    }

    public List<VacinaInfoDTO> montarVacinasInfo(List<Vacina> vacinasDoPet) {
        return vacinasDoPet.stream()
                .map(vacina -> {
                    String statusReforco = determinarStatusReforco(vacina, vacinasDoPet);
                    Vacina doseQueConcluiu = buscarDoseQueConcluiReforco(vacina, vacinasDoPet);
                    return VacinaInfoDTO.fromVacina(
                            vacina,
                            statusReforco,
                            podeConcluirReforco(vacina, vacinasDoPet),
                            doseQueConcluiu != null ? doseQueConcluiu.getDataAplicacao() : null
                    );
                })
                .toList();
    }

    public List<VacinaGrupoDTO> montarGruposHistorico(List<VacinaInfoDTO> vacinas) {
        Map<String, List<VacinaInfoDTO>> grupos = new LinkedHashMap<>();

        for (VacinaInfoDTO vacina : vacinas) {
            grupos.computeIfAbsent(getVacinaGroupKey(vacina), key -> new java.util.ArrayList<>())
                    .add(vacina);
        }

        return grupos.entrySet().stream()
                .map(entry -> montarGrupo(entry.getKey(), entry.getValue()))
                .sorted((primeiro, segundo) -> {
                    int prioridade = Integer.compare(getPrioridadeGrupo(primeiro), getPrioridadeGrupo(segundo));
                    if (prioridade != 0) {
                        return prioridade;
                    }

                    if (primeiro.proximaDose() != null && segundo.proximaDose() != null) {
                        int porReforco = primeiro.proximaDose().dataReforco().compareTo(segundo.proximaDose().dataReforco());
                        if (porReforco != 0) {
                            return porReforco;
                        }
                    }

                    return primeiro.nomeVacina().compareToIgnoreCase(segundo.nomeVacina());
                })
                .toList();
    }

    public String determinarStatusReforco(Vacina vacina, List<Vacina> vacinasDoPet) {
        if (vacina.getDataReforco() == null) {
            return STATUS_REFORCO_SEM_REFORCO;
        }

        return buscarDoseQueConcluiReforco(vacina, vacinasDoPet) != null
                ? STATUS_REFORCO_CONCLUIDO
                : STATUS_REFORCO_PENDENTE;
    }

    public boolean podeConcluirReforco(Vacina vacina, List<Vacina> vacinasDoPet) {
        return STATUS_REFORCO_PENDENTE.equals(determinarStatusReforco(vacina, vacinasDoPet))
                && vacina.getDataReforco() != null
                && !vacina.getDataReforco().isAfter(LocalDate.now());
    }

    public Vacina buscarDoseQueConcluiReforco(Vacina vacina, List<Vacina> vacinasDoPet) {
        if (vacina.getDataReforco() == null) {
            return null;
        }

        return vacinasDoPet.stream()
                .filter(candidata -> !candidata.getId().equals(vacina.getId()))
                .filter(candidata -> ehMesmaVacinaLogica(vacina, candidata))
                .filter(candidata -> ehMaisRecente(candidata, vacina))
                .filter(candidata -> !candidata.getDataAplicacao().isBefore(vacina.getDataReforco()))
                .sorted((primeira, segunda) -> {
                    int comparacaoPorData = primeira.getDataAplicacao().compareTo(segunda.getDataAplicacao());
                    if (comparacaoPorData != 0) {
                        return comparacaoPorData;
                    }
                    return primeira.getId().compareTo(segunda.getId());
                })
                .findFirst()
                .orElse(null);
    }

    public Vacina buscarVacinaPorId(Long vacinaId) {
        return buscarVacinaDoTutorLogado(vacinaId);
    }

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método recebia VacinaCadastroDTO (DTO web legado) de formulários Thymeleaf.
     * Na arquitetura moderna (Vue.js + API REST), a atualização usa:
     * PetApiController.atualizarVacina() que recebe VacinaCadastroRequestDTO (DTO da API)
     *
     * Mantido comentado para referência histórica.
     */
    /*
    @Transactional
    public void atualizarVacina(Long vacinaId, VacinaCadastroDTO dto) {
        Vacina vacinaParaAtualizar = buscarVacinaDoTutorLogado(vacinaId);

        // Use nome_customizado instead of nome_vacina (deprecated column)
        vacinaParaAtualizar.setNomeCustomizado(dto.nomeVacina());
        vacinaParaAtualizar.setDataAplicacao(dto.dataAplicacao());
        vacinaParaAtualizar.setDataReforco(dto.dataReforco());

        vacinaRepository.save(vacinaParaAtualizar);
    }
    */

    private VacinaGrupoDTO montarGrupo(String key, List<VacinaInfoDTO> dosesDoGrupo) {
        List<VacinaInfoDTO> dosesOrdenadas = dosesDoGrupo.stream()
                .sorted(getComparatorPorDataAplicacaoMaisRecente())
                .toList();

        VacinaInfoDTO proximaDose = getProximaDoseDoGrupo(dosesOrdenadas);
        String nomeVacina = dosesDoGrupo.stream()
                .map(VacinaInfoDTO::nomeVacina)
                .filter(nome -> nome != null && !nome.isBlank())
                .findFirst()
                .orElse("Vacina não especificada");

        return new VacinaGrupoDTO(
                key,
                nomeVacina,
                dosesOrdenadas.size(),
                determinarStatusGrupo(proximaDose, dosesOrdenadas),
                proximaDose,
                dosesOrdenadas
        );
    }

    private VacinaInfoDTO getProximaDoseDoGrupo(List<VacinaInfoDTO> doses) {
        return doses.stream()
                .filter(vacina -> STATUS_REFORCO_PENDENTE.equals(vacina.statusReforco()))
                .filter(vacina -> vacina.dataReforco() != null)
                .sorted(Comparator
                        .comparing(VacinaInfoDTO::dataReforco)
                        .thenComparing(VacinaInfoDTO::id, Comparator.reverseOrder()))
                .findFirst()
                .orElse(null);
    }

    private String determinarStatusGrupo(VacinaInfoDTO proximaDose, List<VacinaInfoDTO> doses) {
        if (proximaDose != null) {
            if (proximaDose.podeConcluirReforco() && proximaDose.dataReforco().isBefore(LocalDate.now())) {
                return STATUS_GRUPO_REFORCO_ATRASADO;
            }

            if (proximaDose.podeConcluirReforco()) {
                return STATUS_GRUPO_REGISTRAR_HOJE;
            }

            return STATUS_GRUPO_REFORCO_AGENDADO;
        }

        boolean temReforcoConcluido = doses.stream()
                .anyMatch(vacina -> STATUS_REFORCO_CONCLUIDO.equals(vacina.statusReforco()));

        return temReforcoConcluido
                ? STATUS_GRUPO_HISTORICO_EM_DIA
                : STATUS_GRUPO_SEM_PENDENCIAS;
    }

    private int getPrioridadeGrupo(VacinaGrupoDTO grupo) {
        return switch (grupo.statusGrupo()) {
            case STATUS_GRUPO_REFORCO_ATRASADO -> 0;
            case STATUS_GRUPO_REGISTRAR_HOJE -> 1;
            case STATUS_GRUPO_REFORCO_AGENDADO -> 2;
            default -> 3;
        };
    }

    private Comparator<VacinaInfoDTO> getComparatorPorDataAplicacaoMaisRecente() {
        return Comparator
                .comparing(VacinaInfoDTO::dataAplicacao, Comparator.reverseOrder())
                .thenComparing(VacinaInfoDTO::id, Comparator.reverseOrder());
    }

    @Transactional
    public void excluirVacina(Long vacinaId) {
        Vacina vacinaParaExcluir = buscarVacinaDoTutorLogado(vacinaId);
        vacinaRepository.delete(vacinaParaExcluir);
    }

    private String getVacinaGroupKey(VacinaInfoDTO vacina) {
        if (vacina.vacinaModeloId() != null) {
            return "modelo-" + vacina.vacinaModeloId();
        }

        return "nome-" + normalizarNome(vacina.nomeVacina());
    }

    private boolean ehMesmaVacinaLogica(Vacina atual, Vacina candidata) {
        Long modeloAtualId = atual.getVacinaModelo() != null ? atual.getVacinaModelo().getId() : null;
        Long modeloCandidatoId = candidata.getVacinaModelo() != null ? candidata.getVacinaModelo().getId() : null;

        if (modeloAtualId != null && modeloCandidatoId != null) {
            return modeloAtualId.equals(modeloCandidatoId);
        }

        if (modeloAtualId == null && modeloCandidatoId == null) {
            return normalizarNome(atual.getNomeCustomizado()).equals(normalizarNome(candidata.getNomeCustomizado()));
        }

        return normalizarNome(atual.getNomeVacinaCompleto()).equals(normalizarNome(candidata.getNomeVacinaCompleto()));
    }

    private boolean ehMaisRecente(Vacina candidata, Vacina atual) {
        if (candidata.getDataAplicacao().isAfter(atual.getDataAplicacao())) {
            return true;
        }

        return candidata.getDataAplicacao().isEqual(atual.getDataAplicacao())
                && candidata.getId() != null
                && atual.getId() != null
                && candidata.getId() > atual.getId();
    }

    private String normalizarNome(String nomeVacina) {
        return nomeVacina == null ? "" : nomeVacina.trim().toLowerCase(Locale.ROOT);
    }

    private void validarDatasVacina(LocalDate dataAplicacao, LocalDate dataReforco) {
        if (dataAplicacao != null && dataAplicacao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de aplicação não pode ser no futuro");
        }

        if (dataAplicacao != null && dataReforco != null && !dataReforco.isAfter(dataAplicacao)) {
            throw new IllegalArgumentException("Data de reforço deve ser posterior à data de aplicação");
        }
    }

    private Vacina buscarVacinaDoTutorLogado(Long vacinaId) {
        Tutor tutorLogado = usuarioLogadoService.getTutorAutenticado();

        Vacina vacina = vacinaRepository.findById(vacinaId)
                .orElseThrow(() -> new RuntimeException("Vacina com ID " + vacinaId + " não encontrada."));

        if (!vacina.getPet().getTutor().getId().equals(tutorLogado.getId())) {
            throw new AccessDeniedException("Você não tem permissão para acessar este recurso.");
        }

        return vacina;
    }
}
