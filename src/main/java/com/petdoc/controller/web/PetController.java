package com.petdoc.controller.web;

import com.petdoc.dto.web.PetCadastroDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Vacina;
import com.petdoc.service.PetService;
import com.petdoc.service.VacinaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final VacinaService vacinaService;

    public PetController(PetService petService, VacinaService vacinaService) {
        this.petService = petService;
        this.vacinaService = vacinaService;
    }

    /**
     * GET /pets/novo
     * Exibe o formulário de cadastro de um novo pet.
     */
    @GetMapping("/novo")
    public String exibirFormularioCadastro(Model model) {
        model.addAttribute("petDTO", new PetCadastroDTO(null, null, null, null));
        model.addAttribute("isEditMode", false);
        return "pets/pet-form";
    }

    /**
     * POST /pets
     * Processa o salvamento de um novo pet.
     */
    @PostMapping
    public String salvarNovoPet(@Valid @ModelAttribute("petDTO") PetCadastroDTO petDTO,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "pets/pet-form"; // Tendo erros de validação, retorna ao formulário
        }
        petService.salvarPet(petDTO);
        redirectAttributes.addFlashAttribute("sucesso", "Pet cadastrado com sucesso!");
        return "redirect:/dashboard";
    }

    /**
     * GET /pets/{id}/editar
     * Exibe o formulário de edição de um pet existente.
     */
    @GetMapping("/{id}/editar")
    public String exibirFormularioEdicao(@PathVariable Long id, Model model) {
        Pet pet = petService.buscarPetPorId(id);
        // Aqui converte a entidade de volta para um DTO para preencher o formulário
        PetCadastroDTO petDTO = new PetCadastroDTO(pet.getNome(), pet.getEspecie(), pet.getRaca(), pet.getDataNascimento());

        model.addAttribute("petDTO", petDTO);
        model.addAttribute("petId", id);
        model.addAttribute("isEditMode", true);

        return "pets/pet-form";
    }

    /**
     * POST /pets/{id}
     * Processa a atualização de um pet existente.
     */
    @PostMapping("/{id}")
    public String atualizarPet(@PathVariable Long id,
                               @Valid @ModelAttribute("petDTO") PetCadastroDTO petDTO,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("petId", id);
            return "pets/pet-form";
        }
        petService.atualizarPet(id, petDTO);
        redirectAttributes.addFlashAttribute("sucesso", "Dados do pet atualizados com sucesso!");
        return "redirect:/dashboard";
    }

    /**
     * POST /pets/{id}/excluir
     * Processa a exclusão de um pet.
     */
    @PostMapping("/{id}/excluir")
    public String excluirPet(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            petService.excluirPet(id);
            redirectAttributes.addFlashAttribute("sucesso", "Pet excluído com sucesso.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir o pet: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/{id}")
    public String exibirDetalhesDoPet(@PathVariable Long id, Model model) {

        Pet pet = petService.buscarPetPorId(id);
        List<Vacina> vacinas = vacinaService.listarVacinasPorPet(id);

        model.addAttribute("pet", pet);
        model.addAttribute("vacinas", vacinas);
        return "pets/pet-detalhes";
    }
}