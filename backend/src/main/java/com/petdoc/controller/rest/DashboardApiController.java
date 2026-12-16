package com.petdoc.controller.rest;

import com.petdoc.dto.api.dashboard.*;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.service.PetService;
import com.petdoc.service.TutorService;
import com.petdoc.service.VacinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para o Dashboard consumido pelo frontend Angular
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardApiController {

    private final PetService petService;
    private final TutorService tutorService;
    private final VacinaService vacinaService;

    public DashboardApiController(PetService petService, TutorService tutorService, VacinaService vacinaService) {
        this.petService = petService;
        this.tutorService = tutorService;
        this.vacinaService = vacinaService;
    }

    /**
     * Endpoint para obter todos os dados do dashboard
     */
    @GetMapping
    public ResponseEntity<DashboardDTO> getDashboard(
            @RequestParam(required = false) String especie,
            @RequestParam(required = false) String busca,
            Authentication authentication
    ) {
        try {
            Tutor tutor = buscarTutorAutenticado(authentication);
            List<PetDTO> petDTOs = montarPetsDashboard(especie, busca);
            DashboardDTO.KPIsDTO kpis = montarKpis(tutor.getId());
            DashboardDTO dashboard = new DashboardDTO(petDTOs, kpis, tutor.getNome());

            return ResponseEntity.ok(dashboard);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private Tutor buscarTutorAutenticado(Authentication authentication) {
        return tutorService.buscarTutorPorEmail(authentication.getName());
    }

    private List<PetDTO> montarPetsDashboard(String especie, String busca) {
        List<Pet> pets = petService.listarPetsDoTutor(especie);
        return aplicarFiltroBusca(pets, busca).stream()
                .map(this::montarPetComResumoVacinal)
                .collect(Collectors.toList());
    }

    private List<Pet> aplicarFiltroBusca(List<Pet> pets, String busca) {
        if (busca == null || busca.trim().isEmpty()) {
            return pets;
        }

        String buscaLower = busca.toLowerCase().trim();
        return pets.stream()
                .filter(pet -> pet.getNome().toLowerCase().contains(buscaLower) ||
                        (pet.getRaca() != null && pet.getRaca().toLowerCase().contains(buscaLower)))
                .collect(Collectors.toList());
    }

    private PetDTO montarPetComResumoVacinal(Pet pet) {
        List<Vacina> vacinas = vacinaService.listarVacinasPorPet(pet.getId());
        VacinaService.ResumoVacinal resumoDoPet = vacinaService.calcularResumoVacinal(vacinas);

        return PetDTO.fromEntityWithVaccineStats(
                pet,
                resumoDoPet.totalAplicadas(),
                resumoDoPet.vacinasVencidas(),
                resumoDoPet.vacinasProximas()
        );
    }

    private DashboardDTO.KPIsDTO montarKpis(Long tutorId) {
        long totalPets = petService.contarPetsPorTutor(tutorId);
        VacinaService.ResumoVacinal resumoDoTutor = vacinaService.calcularResumoVacinalPorTutor(tutorId);

        return new DashboardDTO.KPIsDTO(
                (int) totalPets,
                resumoDoTutor.totalAplicadas(),
                resumoDoTutor.vacinasVencidas(),
                resumoDoTutor.vacinasProximas()
        );
    }

    @PostMapping("/pets")
    public ResponseEntity<PetResponseDTO> criarPet(
            @Valid @RequestBody PetCadastroRequestDTO petDTO,
            Authentication authentication
    ) {
        try {
            Tutor tutor = tutorService.buscarTutorPorEmail(authentication.getName());
            Pet pet = criarPetParaTutor(petDTO, tutor);
            Pet petSalvo = petService.salvarPet(pet);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(PetResponseDTO.sucesso("Pet cadastrado com sucesso!", PetDTO.fromEntity(petSalvo)));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PetResponseDTO.erro("Erro ao cadastrar pet: " + e.getMessage()));
        }
    }

    /**
     * Endpoint para atualizar um pet existente
     * A validação de ownership é feita no PetService.buscarPetPorId()
     */
    @PutMapping("/pets/{id}")
    public ResponseEntity<PetResponseDTO> atualizarPet(
            @PathVariable Long id,
            @Valid @RequestBody PetCadastroRequestDTO petDTO,
            Authentication authentication
    ) {
        try {
            Pet pet = petService.buscarPetPorId(id);
            aplicarDadosPet(pet, petDTO);
            Pet petAtualizado = petService.salvarPet(pet);

            return ResponseEntity.ok(PetResponseDTO.sucesso("Pet atualizado com sucesso!", PetDTO.fromEntity(petAtualizado)));

        } catch (org.springframework.security.access.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(PetResponseDTO.erro("Você não tem permissão para editar este pet"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(PetResponseDTO.erro("Pet não encontrado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PetResponseDTO.erro("Erro ao atualizar pet: " + e.getMessage()));
        }
    }

    private Pet criarPetParaTutor(PetCadastroRequestDTO petDTO, Tutor tutor) {
        Pet pet = new Pet();
        aplicarDadosPet(pet, petDTO);
        pet.setTutor(tutor);
        return pet;
    }

    private void aplicarDadosPet(Pet pet, PetCadastroRequestDTO petDTO) {
        pet.setNome(petDTO.nome());
        pet.setEspecie(petDTO.especie());
        pet.setRaca(petDTO.raca());
        pet.setDataNascimento(petDTO.dataNascimento());
    }

    /**
     * Endpoint para excluir um pet
     * A validação de ownership é feita no PetService.excluirPet()
     */
    @DeleteMapping("/pets/{id}")
    public ResponseEntity<PetResponseDTO> excluirPet(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            petService.excluirPet(id);

            return ResponseEntity.ok(PetResponseDTO.sucesso("Pet excluído com sucesso!", null));

        } catch (org.springframework.security.access.AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(PetResponseDTO.erro("Você não tem permissão para excluir este pet"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(PetResponseDTO.erro("Pet não encontrado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PetResponseDTO.erro("Erro ao excluir pet: " + e.getMessage()));
        }
    }
}
