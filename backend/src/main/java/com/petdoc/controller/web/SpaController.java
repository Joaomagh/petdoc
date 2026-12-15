package com.petdoc.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entrega o frontend Angular (SPA) para qualquer rota de navegação.
 *
 * Rotas como /dashboard ou /pets/42 não existem como arquivo: o Angular as resolve no navegador.
 * Requisições de API, Swagger, Actuator e arquivos com extensão (.js, .css, .png...) não passam por aqui.
 */
@Controller
public class SpaController {

    private static final String ROTA_SPA = "{rota:^(?!api$|swagger-ui$|v3$|actuator$)[^\\.]*}";

    @GetMapping({"/", "/" + ROTA_SPA, "/" + ROTA_SPA + "/**"})
    public String index() {
        return "forward:/index.html";
    }
}
