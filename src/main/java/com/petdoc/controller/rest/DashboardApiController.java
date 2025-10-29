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

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para o Dashboard modernizado com Vue.js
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
            Tutor tutor = tutorService.buscarTutorPorEmail(authentication.getName());
            Long tutorId = tutor.getId();
            long totalPets = petService.contarPetsPorTutor(tutorId);
            long totalVacinas = vacinaService.contarTotalVacinasPorTutor(tutorId);
            long totalVencidas = vacinaService.contarVacinasVencidas(tutorId);
            long totalLembretes = vacinaService.contarLembretesAtivos(tutorId);

            List<Pet> pets = petService.listarPetsDoTutor(especie);

            if (busca != null && !busca.trim().isEmpty()) {
                String buscaLower = busca.toLowerCase().trim();
                pets = pets.stream()
                        .filter(pet -> pet.getNome().toLowerCase().contains(buscaLower) ||
                                (pet.getRaca() != null && pet.getRaca().toLowerCase().contains(buscaLower)))
                        .collect(Collectors.toList());
            }

            List<PetDTO> petDTOs = pets.stream()
                    .map(pet -> {
                        List<Vacina> vacinas = vacinaService.listarVacinasPorPet(pet.getId());
                        int totalVacinasPet = vacinas.size();
                        int vacinasVencidasPet = (int) vacinas.stream()
                                .filter(v -> v.getDataReforco() != null && v.getDataReforco().isBefore(LocalDate.now()))
                                .count();
                        int vacinasProximasPet = (int) vacinas.stream()
                                .filter(v -> v.getDataReforco() != null &&
                                        !v.getDataReforco().isBefore(LocalDate.now()) &&
                                        v.getDataReforco().isBefore(LocalDate.now().plusDays(30)))
                                .count();
                        return PetDTO.fromEntityWithVaccineStats(pet, totalVacinasPet, vacinasVencidasPet, vacinasProximasPet);
                    })
                    .collect(Collectors.toList());

            DashboardDTO.KPIsDTO kpis = new DashboardDTO.KPIsDTO(
                    (int) totalPets,
                    (int) totalVacinas,
                    (int) totalVencidas,
                    (int) totalLembretes
            );

            DashboardDTO dashboard = new DashboardDTO(petDTOs, kpis, tutor.getNome());

            return ResponseEntity.ok(dashboard);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/pets")
    public ResponseEntity<PetResponseDTO> criarPet(
            @Valid @RequestBody PetCadastroRequestDTO petDTO,
            Authentication authentication
    ) {
        try {
            Tutor tutor = tutorService.buscarTutorPorEmail(authentication.getName());

            Pet pet = new Pet();
            pet.setNome(petDTO.nome());
            pet.setEspecie(petDTO.especie());
            pet.setRaca(petDTO.raca());
            pet.setDataNascimento(petDTO.dataNascimento());
            pet.setTutor(tutor);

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
     */
    @PutMapping("/pets/{id}")
    public ResponseEntity<PetResponseDTO> atualizarPet(
            @PathVariable Long id,
            @Valid @RequestBody PetCadastroRequestDTO petDTO,
            Authentication authentication
    ) {
        try {
            Pet pet = petService.buscarPetPorId(id);

            Tutor tutor = tutorService.buscarTutorPorEmail(authentication.getName());
            if (!pet.getTutor().getId().equals(tutor.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(PetResponseDTO.erro("Você não tem permissão para editar este pet"));
            }

            pet.setNome(petDTO.nome());
            pet.setEspecie(petDTO.especie());
            pet.setRaca(petDTO.raca());
            pet.setDataNascimento(petDTO.dataNascimento());

            Pet petAtualizado = petService.salvarPet(pet);

            return ResponseEntity.ok(PetResponseDTO.sucesso("Pet atualizado com sucesso!", PetDTO.fromEntity(petAtualizado)));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(PetResponseDTO.erro("Pet não encontrado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PetResponseDTO.erro("Erro ao atualizar pet: " + e.getMessage()));
        }
    }

    @DeleteMapping("/pets/{id}")
    public ResponseEntity<PetResponseDTO> excluirPet(
            @PathVariable Long id,
            Authentication authentication
    ) {
        try {
            Pet pet = petService.buscarPetPorId(id);

            Tutor tutor = tutorService.buscarTutorPorEmail(authentication.getName());
            if (!pet.getTutor().getId().equals(tutor.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(PetResponseDTO.erro("Você não tem permissão para excluir este pet"));
            }

            petService.excluirPet(id);

            return ResponseEntity.ok(PetResponseDTO.sucesso("Pet excluído com sucesso!", null));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(PetResponseDTO.erro("Pet não encontrado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(PetResponseDTO.erro("Erro ao excluir pet: " + e.getMessage()));
        }
    }
}