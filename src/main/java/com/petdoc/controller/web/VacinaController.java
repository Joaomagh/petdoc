package com.petdoc.controller.web;

import com.petdoc.dto.web.VacinaCadastroDTO;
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

@Controller
@RequestMapping("/pets/{petId}/vacinas")
public class VacinaController {

    private final VacinaService vacinaService;
    private final PetService petService;

    public VacinaController(VacinaService vacinaService, PetService petService) {
        this.vacinaService = vacinaService;
        this.petService = petService;
    }

    /**
     * GET /pets/{petId}/vacinas/nova
     * Exibe o formulário de cadastro de uma nova vacina.
     */
    @GetMapping("/nova")
    public String exibirFormularioCadastro(@PathVariable Long petId, Model model) {
        Pet pet = petService.buscarPetPorId(petId);

        model.addAttribute("vacinaDTO", new VacinaCadastroDTO(null, null, null, petId));
        model.addAttribute("pet", pet);
        model.addAttribute("isEditMode", false);
        return "vacinas/vacina-form";
    }

    /**
     * POST /pets/{petId}/vacinas
     * Processa o salvamento da new vacina.
     */
    @PostMapping
    public String salvarNovaVacina(@PathVariable Long petId,
                                   @Valid @ModelAttribute("vacinaDTO") VacinaCadastroDTO vacinaDTO,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            // Se houver erros, recarrega a página do formulário
            Pet pet = petService.buscarPetPorId(petId);
            model.addAttribute("pet", pet);
            model.addAttribute("isEditMode", false);
            return "vacinas/vacina-form";
        }

        vacinaService.salvarVacina(petId, vacinaDTO);
        redirectAttributes.addFlashAttribute("sucesso", "Vacina cadastrada com sucesso!");
        return "redirect:/pets/" + petId;
    }

    /**
     * GET /pets/{petId}/vacinas/{vacinaId}/editar
     * Exibe o formulário de edição de uma vacina existente.
     */
    @GetMapping("/{vacinaId}/editar")
    public String exibirFormularioEdicao(@PathVariable Long petId,
                                         @PathVariable Long vacinaId, Model model) {
        Vacina vacina = vacinaService.buscarVacinaPorId(vacinaId);
        Pet pet = vacina.getPet();

        VacinaCadastroDTO vacinaDTO = new VacinaCadastroDTO(
                vacina.getNomeVacina(),
                vacina.getDataAplicacao(),
                vacina.getDataReforco(),
                petId
        );

        model.addAttribute("vacinaDTO", vacinaDTO);
        model.addAttribute("pet", pet);
        model.addAttribute("vacinaId", vacinaId);
        model.addAttribute("isEditMode", true);

        return "vacinas/vacina-form";
    }

    /**
     * POST /pets/{petId}/vacinas/{vacinaId}/editar
     * Processa a atualização de uma vacina existente.
     * (/pets/{petId}/vacinas/{vacinaId} para o POST de atualização)
     */
    @PostMapping("/{vacinaId}")
    public String atualizarVacina(@PathVariable Long petId,
                                  @PathVariable Long vacinaId,
                                  @Valid @ModelAttribute("vacinaDTO") VacinaCadastroDTO vacinaDTO,
                                  BindingResult bindingResult,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            Pet pet = petService.buscarPetPorId(petId);
            model.addAttribute("pet", pet);
            model.addAttribute("vacinaId", vacinaId);
            model.addAttribute("isEditMode", true);
            return "vacinas/vacina-form";
        }

        vacinaService.atualizarVacina(vacinaId, vacinaDTO);
        redirectAttributes.addFlashAttribute("sucesso", "Vacina atualizada com sucesso!");
        return "redirect:/pets/" + petId;
    }

    /**
     * POST /pets/{petId}/vacinas/{vacinaId}/excluir
     * Processa a exclusão de uma vacina.
     */
    @PostMapping("/{vacinaId}/excluir")
    public String excluirVacina(@PathVariable Long petId,
                                @PathVariable Long vacinaId,
                                RedirectAttributes redirectAttributes) {
        try {
            vacinaService.excluirVacina(vacinaId);
            redirectAttributes.addFlashAttribute("sucesso", "Vacina excluída com sucesso.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir a vacina: " + e.getMessage());
        }
        return "redirect:/pets/" + petId;
    }
}