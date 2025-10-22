package com.petdoc.controller.rest;

import com.petdoc.dto.api.pet.*;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.service.PetService;
import com.petdoc.service.VacinaService;
import com.petdoc.security.UsuarioLogadoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
public class PetApiController {

    private final PetService petService;
    private final VacinaService vacinaService;
    private final UsuarioLogadoService usuarioLogadoService;

    public PetApiController(PetService petService,
                            VacinaService vacinaService,
                            UsuarioLogadoService usuarioLogadoService) {
        this.petService = petService;
        this.vacinaService = vacinaService;
        this.usuarioLogadoService = usuarioLogadoService;
    }

    /**
     * Endpoint REST que retorna os detalhes completos de um pet com suas vacinas
     */
    @GetMapping("/{id}")
    public ResponseEntity<PetDetalhesDTO> getPetById(@PathVariable Long id) {
        try {
            Pet pet = petService.buscarPetPorId(id);
            List<Vacina> vacinas = vacinaService.listarVacinasPorPet(id);
            Tutor tutor = usuarioLogadoService.getTutorAutenticado();

            PetDetalhesDTO dto = PetDetalhesDTO.fromPet(pet, vacinas, tutor.getNome());
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint REST para criar uma nova vacina
     */
    @PostMapping("/{petId}/vacinas")
    public ResponseEntity<VacinaResponseDTO> criarVacina(
            @PathVariable Long petId,
            @Valid @RequestBody VacinaCadastroRequestDTO dto) {
        try {
            Vacina vacina = new Vacina();
            vacina.setNomeVacina(dto.nomeVacina());
            vacina.setDataAplicacao(dto.dataAplicacao());
            vacina.setDataReforco(dto.dataReforco());

            Pet pet = petService.buscarPetPorId(petId);
            vacina.setPet(pet);

            Vacina vacinaSalva = vacinaService.salvarVacina(vacina);

            return ResponseEntity.ok(VacinaResponseDTO.sucesso(
                    "Vacina cadastrada com sucesso!",
                    VacinaInfoDTO.fromVacina(vacinaSalva)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(VacinaResponseDTO.erro("Erro ao cadastrar vacina: " + e.getMessage()));
        }
    }

    /**
     * Endpoint REST para buscar uma vacina específica
     */
    @GetMapping("/{petId}/vacinas/{vacinaId}")
    public ResponseEntity<VacinaInfoDTO> getVacina(
            @PathVariable Long petId,
            @PathVariable Long vacinaId) {
        try {
            Vacina vacina = vacinaService.buscarVacinaPorId(vacinaId);
            return ResponseEntity.ok(VacinaInfoDTO.fromVacina(vacina));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Endpoint REST para atualizar uma vacina
     */
    @PutMapping("/{petId}/vacinas/{vacinaId}")
    public ResponseEntity<VacinaResponseDTO> atualizarVacina(
            @PathVariable Long petId,
            @PathVariable Long vacinaId,
            @Valid @RequestBody VacinaCadastroRequestDTO dto) {
        try {
            Vacina vacina = vacinaService.buscarVacinaPorId(vacinaId);
            vacina.setNomeVacina(dto.nomeVacina());
            vacina.setDataAplicacao(dto.dataAplicacao());
            vacina.setDataReforco(dto.dataReforco());

            Vacina vacinaAtualizada = vacinaService.salvarVacina(vacina);

            return ResponseEntity.ok(VacinaResponseDTO.sucesso(
                    "Vacina atualizada com sucesso!",
                    VacinaInfoDTO.fromVacina(vacinaAtualizada)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(VacinaResponseDTO.erro("Erro ao atualizar vacina: " + e.getMessage()));
        }
    }

    /**
     * Endpoint REST para excluir uma vacina
     */
    @DeleteMapping("/{petId}/vacinas/{vacinaId}")
    public ResponseEntity<VacinaResponseDTO> excluirVacina(
            @PathVariable Long petId,
            @PathVariable Long vacinaId) {
        try {
            vacinaService.excluirVacina(vacinaId);
            return ResponseEntity.ok(VacinaResponseDTO.sucesso(
                    "Vacina excluída com sucesso!", null
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(VacinaResponseDTO.erro("Erro ao excluir vacina: " + e.getMessage()));
        }
    }
}