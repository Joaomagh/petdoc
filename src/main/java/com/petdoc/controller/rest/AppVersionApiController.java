package com.petdoc.controller.rest;

import com.petdoc.config.AppVersionConfig;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller REST para fornecer informações de versão da aplicação
 */
@RestController
@RequestMapping("/api/version")
public class AppVersionApiController {

    private final AppVersionConfig appVersionConfig;

    public AppVersionApiController(AppVersionConfig appVersionConfig) {
        this.appVersionConfig = appVersionConfig;
    }

    /**
     * Endpoint público para obter a versão da aplicação
     */
    @GetMapping
    public ResponseEntity<Map<String, String>> getVersion() {
        return ResponseEntity.ok(Map.of("version", appVersionConfig.getVersion()));
    }
}
