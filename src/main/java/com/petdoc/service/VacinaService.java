package com.petdoc.service;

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
import java.util.List;

@Service
public class VacinaService {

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

    @Transactional
    public void excluirVacina(Long vacinaId) {
        Vacina vacinaParaExcluir = buscarVacinaDoTutorLogado(vacinaId);
        vacinaRepository.delete(vacinaParaExcluir);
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