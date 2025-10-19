package com.petdoc.controller.web;

import com.petdoc.dto.web.VacinaCadastroDTO;
import com.petdoc.service.VacinaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/vacinas") // URL base para tudo relacionado a vacinas

// Controlador para gerenciar vacinas de pets
public class VacinaController {

    private VacinaService vacinaService;

    public VacinaController(VacinaService vacinaService) {
        this.vacinaService = vacinaService;
    }

    // GET /vacinas/formulario/{petId}
    @GetMapping("/formulario/{petId}")
    public String carregaPaginaFormulario(@PathVariable Long petId, Model model) {

        model.addAttribute("petId", petId);
        model.addAttribute("vacinaCadastroDTO", new VacinaCadastroDTO(null, null, null, petId));
        return "vacina/formulario";
    }

    // POST /vacinas
    @PostMapping
    public String cadastraNovaVacina(VacinaCadastroDTO dados) {
        vacinaService.cadastrar(dados);
        return "redirect:/pets/" + dados.petId();
    }
}