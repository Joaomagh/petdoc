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

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método GET exibia um formulário Thymeleaf para cadastro de pet.
     * Na arquitetura moderna (Vue.js + API REST), os formulários são componentes Vue.js
     * e os dados são enviados via POST /api/dashboard/pets (ver DashboardApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
    @GetMapping("/novo")
    public String exibirFormularioCadastro(Model model) {
        model.addAttribute("petDTO", new PetCadastroDTO(null, null, null, null));
        model.addAttribute("isEditMode", false);
        return "pets/pet-form";
    }
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava formulários HTML tradicionais para criar pets.
     * Na arquitetura moderna (Vue.js + API REST), a criação é feita via:
     * POST /api/dashboard/pets (ver DashboardApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método GET exibia um formulário Thymeleaf preenchido para edição de pet.
     * Na arquitetura moderna (Vue.js + API REST), a edição é feita via modais Vue.js
     * e os dados são enviados via PUT /api/dashboard/pets/{id} (ver DashboardApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava formulários HTML tradicionais para atualizar pets.
     * Na arquitetura moderna (Vue.js + API REST), a atualização é feita via:
     * PUT /api/dashboard/pets/{id} (ver DashboardApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava exclusão de pets via formulário HTML.
     * Na arquitetura moderna (Vue.js + API REST), a exclusão é feita via:
     * DELETE /api/dashboard/pets/{id} (ver DashboardApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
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
    */

    @GetMapping("/{id}")
    public String exibirDetalhesDoPet(@PathVariable Long id, Model model) {
        // Redireciona para a versão Vue.js moderna
        return "pets/pet-detalhes";
    }
}