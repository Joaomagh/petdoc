package com.petdoc.controller.web;

import com.petdoc.service.TutorService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * CONTROLLER VAZIO - Reservado para futura expansão
 * 
 * Este controller foi criado para seguir o padrão de organização de controllers web,
 * mas atualmente não possui métodos implementados.
 * 
 * Na arquitetura atual (Vue.js + API REST):
 * - Operações de tutor (login, cadastro, perfil) são gerenciadas por:
 *   - AuthApiController (login, registro)
 *   - ProfileApiController (perfil, senha)
 * 
 * Este controller permanece vazio e pode ser usado no futuro se houver necessidade
 * de servir páginas HTML específicas para tutores.
 */
@Controller
@RequestMapping("/tutores")
public class TutorController {

    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    // Controller reservado para futura expansão
}