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
     * Exibe a versão moderna do dashboard com Vue.js
     */
    @GetMapping("/dashboard")
    public String exibirDashboardVue() {
        return "dashboard";
    }

    /**
     * Exibe a página de perfil do usuário com Vue.js
     */
    @GetMapping("/perfil")
    public String exibirPerfil() {
        return "perfil/index";
    }

    @GetMapping("/ajuda")
    public String exibirAjuda() {
        return "ajuda";
    }
}