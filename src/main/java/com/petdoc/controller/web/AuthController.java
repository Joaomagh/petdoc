package com.petdoc.controller.web;

import com.petdoc.dto.web.TutorCadastroDTO;
import com.petdoc.service.TutorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final TutorService tutorService;

    public AuthController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping("/login")
    public String exibirPaginaLogin() {
        return "auth/login";
    }

    @GetMapping("/cadastro")
    public String exibirFormularioCadastroVue() {
        return "auth/cadastro";
    }

    /*
     * CÓDIGO LEGADO - Era Thymeleaf (Renderização Server-Side)
     * Este método POST processava formulários HTML tradicionais com Thymeleaf.
     * Na arquitetura moderna (Vue.js + API REST), o cadastro é feito via:
     * POST /api/auth/registro (ver AuthApiController.java)
     * 
     * Mantido comentado para referência histórica.
     */
    /*
    @PostMapping("/cadastro")
    public String processarCadastro(@Valid @ModelAttribute("tutor") TutorCadastroDTO tutorDTO,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/cadastro";
        }

        try {
            tutorService.cadastrar(tutorDTO);
            redirectAttributes.addFlashAttribute("sucesso", "Cadastro realizado com sucesso! Por favor, faça o login.");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("erroGeral", e.getMessage());
            return "auth/cadastro";
        }
    }
    */
}