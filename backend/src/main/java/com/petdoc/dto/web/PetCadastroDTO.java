package com.petdoc.dto.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

/**
 * DTO LEGADO - Era Thymeleaf (Renderização Server-Side)
 * 
 * Este DTO era usado para receber dados de formulários HTML tradicionais
 * processados pelos controllers web (@Controller) com Thymeleaf.
 * 
 * Na arquitetura moderna (Angular + API REST), os pets são criados/atualizados via:
 * - POST/PUT /api/dashboard/pets usando PetCadastroRequestDTO
 * 
 * IMPORTANTE: Este DTO ainda é usado transitoriamente no AuthApiController.registro()
 * para compatibilidade com TutorService.cadastrar(). Não pode ser totalmente removido
 * até que esse fluxo seja refatorado.
 * 
 * Mantido para referência histórica e compatibilidade transitória.
 */
public record PetCadastroDTO(
        @NotBlank(message = "O nome do pet é obrigatório")
        String nome,

        String especie,
        String raca,

        @PastOrPresent(message = "A data de nascimento não pode ser no futuro")
        LocalDate dataNascimento
) {
}
