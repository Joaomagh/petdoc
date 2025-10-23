package com.petdoc.controller.web;

import com.petdoc.dto.web.PetCadastroDTO;
import com.petdoc.model.Pet;
import com.petdoc.service.PetService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class DashboardController {

    private final PetService petService;

    public DashboardController(PetService petService) {
        this.petService = petService;
    }

    /**
     * Exibe a página principal do dashboard.
     * Busca a lista de pets do usuário logado e a envia para a view.
     */

   /* @GetMapping("/dashboard")
    public String exibirDashboard(Model model, @RequestParam(name = "especie", required = false) String especieFiltro) {

        List<Pet> petsDoTutor = petService.listarPetsDoTutor(especieFiltro);
        model.addAttribute("pets", petsDoTutor);
        model.addAttribute("especieFiltro", especieFiltro);
        model.addAttribute("petDTO", new PetCadastroDTO(null, null, null, null));

        return "dashboard";
    }*/

    /**
     * Exibe a versão moderna do dashboard com Vue.js
     */
    @GetMapping("/dashboard")
    public String exibirDashboardVue() {
        return "dashboard";
    }
}