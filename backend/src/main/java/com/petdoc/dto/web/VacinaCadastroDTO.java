package com.petdoc.dto.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * DTO LEGADO - Era Thymeleaf (Renderização Server-Side)
 * 
 * Este DTO era usado para receber dados de formulários HTML tradicionais
 * processados pelos controllers web (@Controller) com Thymeleaf.
 * 
 * Na arquitetura moderna (Angular + API REST), as vacinas são criadas/atualizadas via:
 * - POST/PUT /api/pets/{petId}/vacinas usando VacinaCadastroRequestDTO
 * 
 * Mantido comentado para referência histórica.
 */
public record VacinaCadastroDTO(

        @NotBlank(message = "O nome da vacina é obrigatório.")
        String nomeVacina,

        @NotNull(message = "A data de aplicação é obrigatória.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataAplicacao,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataReforco,

        @NotNull
        Long petId
) {
}