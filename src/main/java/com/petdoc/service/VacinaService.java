package com.petdoc.service;

import com.petdoc.dto.web.VacinaCadastroDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import com.petdoc.security.UsuarioLogadoService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate; // Importar LocalDate
import java.util.List;

@Service
public class VacinaService {

    private final VacinaRepository vacinaRepository;
    private final PetService petService;
    private final UsuarioLogadoService usuarioLogadoService;

    public VacinaService(VacinaRepository vacinaRepository,
                         PetService petService,
                         UsuarioLogadoService usuarioLogadoService) {
        this.vacinaRepository = vacinaRepository;
        this.petService = petService;
        this.usuarioLogadoService = usuarioLogadoService;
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

    @Transactional
    public void salvarVacina(Long petId, VacinaCadastroDTO dto) {
        Pet pet = petService.buscarPetPorId(petId);

        Vacina novaVacina = new Vacina();
        novaVacina.setNomeVacina(dto.nomeVacina());
        novaVacina.setDataAplicacao(dto.dataAplicacao());
        novaVacina.setDataReforco(dto.dataReforco());
        novaVacina.setPet(pet);

        vacinaRepository.save(novaVacina);
    }

    @Transactional
    public Vacina salvarVacina(Vacina vacina) {
        return vacinaRepository.save(vacina);
    }

    public List<Vacina> listarVacinasPorPet(Long petId) {
        petService.buscarPetPorId(petId);
        return vacinaRepository.findByPetIdOrderByDataAplicacaoDesc(petId);
    }

    public Vacina buscarVacinaPorId(Long vacinaId) {
        return buscarVacinaDoTutorLogado(vacinaId);
    }

    @Transactional
    public void atualizarVacina(Long vacinaId, VacinaCadastroDTO dto) {
        Vacina vacinaParaAtualizar = buscarVacinaDoTutorLogado(vacinaId);

        vacinaParaAtualizar.setNomeVacina(dto.nomeVacina());
        vacinaParaAtualizar.setDataAplicacao(dto.dataAplicacao());
        vacinaParaAtualizar.setDataReforco(dto.dataReforco());

        vacinaRepository.save(vacinaParaAtualizar);
    }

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