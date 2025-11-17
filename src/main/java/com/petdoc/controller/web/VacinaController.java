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

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método GET exibia um formulário Thymeleaf para cadastro de vacina.
     * Na arquitetura moderna (Vue.js + API REST), o formulário é um componente Vue.js
     * carregado em /pets/{id}, e os dados são enviados via POST /api/pets/{petId}/vacinas
     * (ver PetApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
    @GetMapping("/nova")
    public String exibirFormularioCadastro(@PathVariable Long petId, Model model) {
        return "vacinas/vacina-form";
    }
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava formulários HTML tradicionais para criar vacinas.
     * Na arquitetura moderna (Vue.js + API REST), a criação é feita via:
     * POST /api/pets/{petId}/vacinas (ver PetApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método GET exibia um formulário Thymeleaf preenchido para edição de vacina.
     * Na arquitetura moderna (Vue.js + API REST), a edição é feita via modais Vue.js
     * e os dados são enviados via PUT /api/pets/{petId}/vacinas/{vacinaId}
     * (ver PetApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
    @GetMapping("/{vacinaId}/editar")
    public String exibirFormularioEdicao(@PathVariable Long petId,
                                         @PathVariable Long vacinaId, Model model) {
        // Redireciona para a versão Vue.js moderna
        return "vacinas/vacina-form";
    }
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava formulários HTML tradicionais para atualizar vacinas.
     * Na arquitetura moderna (Vue.js + API REST), a atualização é feita via:
     * PUT /api/pets/{petId}/vacinas/{vacinaId} (ver PetApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava exclusão de vacinas via formulário HTML.
     * Na arquitetura moderna (Vue.js + API REST), a exclusão é feita via:
     * DELETE /api/pets/{petId}/vacinas/{vacinaId} (ver PetApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */
}