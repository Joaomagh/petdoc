package com.petdoc.controller.rest;

import com.petdoc.dto.api.pet.*;
import com.petdoc.dto.api.vacina.VacinaModeloDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.model.VacinaModelo;
import com.petdoc.service.CarteiraDigitalService;
import com.petdoc.service.PetService;
import com.petdoc.service.VacinaService;
import com.petdoc.service.VacinaModeloService;
import com.petdoc.security.UsuarioLogadoService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pets")
public class PetApiController {

    private final PetService petService;
    private final VacinaService vacinaService;
    private final VacinaModeloService vacinaModeloService;
    private final UsuarioLogadoService usuarioLogadoService;
    private final CarteiraDigitalService carteiraDigitalService;

    public PetApiController(PetService petService,
                            VacinaService vacinaService,
                            VacinaModeloService vacinaModeloService,
                            UsuarioLogadoService usuarioLogadoService,
                            CarteiraDigitalService carteiraDigitalService) {
        this.petService = petService;
        this.vacinaService = vacinaService;
        this.vacinaModeloService = vacinaModeloService;
        this.usuarioLogadoService = usuarioLogadoService;
        this.carteiraDigitalService = carteiraDigitalService;
    }

    /**
     * Endpoint REST que retorna os detalhes completos de um pet com suas vacinas
     */
    @GetMapping("/{id}")
    public ResponseEntity<PetDetalhesDTO> getPetById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(montarDetalhesPet(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private PetDetalhesDTO montarDetalhesPet(Long petId) {
        Pet pet = petService.buscarPetPorId(petId);
        List<Vacina> vacinas = vacinaService.listarVacinasPorPet(petId);
        Tutor tutor = usuarioLogadoService.getTutorAutenticado();
        List<VacinaInfoDTO> vacinasDTO = vacinaService.montarVacinasInfo(vacinas);
        List<VacinaGrupoDTO> vacinaGroups = vacinaService.montarGruposHistorico(vacinasDTO);

        return PetDetalhesDTO.fromPet(pet, vacinasDTO, vacinaGroups, tutor.getNome());
    }

    /**
     * Endpoint REST para listar vacinas modelo por espécie
     */
    @GetMapping("/{petId}/vacinas-modelo")
    public ResponseEntity<List<VacinaModeloDTO>> listarVacinasModelo(@PathVariable Long petId) {
        try {
            Pet pet = petService.buscarPetPorId(petId);
            List<VacinaModelo> modelos = vacinaModeloService.listarPorEspecie(pet.getEspecie());
            List<VacinaModeloDTO> dtos = modelos.stream()
                    .map(VacinaModeloDTO::fromVacinaModelo)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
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
            Pet pet = petService.buscarPetPorId(petId);

            Vacina vacinaSalva = vacinaService.criarVacina(
                    pet,
                    dto.vacinaModeloId(),
                    dto.nomeCustomizado(),
                    dto.dataAplicacao(),
                    dto.dataReforco(),
                    dto.lote()
            );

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
            Vacina vacinaAtualizada = vacinaService.atualizarVacina(
                    vacinaId,
                    dto.vacinaModeloId(),
                    dto.nomeCustomizado(),
                    dto.dataAplicacao(),
                    dto.dataReforco(),
                    dto.lote()
            );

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

    /**
     * Endpoint REST para gerar a carteira de saúde digital do pet em PDF.
     */
    @GetMapping("/{petId}/carteira-digital")
    public ResponseEntity<byte[]> gerarCarteiraDigital(@PathVariable Long petId) {
        try {
            Pet pet = petService.buscarPetPorId(petId);
            List<Vacina> vacinas = vacinaService.listarVacinasPorPet(petId);
            Tutor tutor = usuarioLogadoService.getTutorAutenticado();

            byte[] pdf = carteiraDigitalService.gerarCarteiraPDF(pet, vacinas, tutor.getNome());

            String filename = "carteira-" + pet.getNome().toLowerCase().replaceAll("[^a-z0-9]", "-") + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename(filename)
                    .build());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
