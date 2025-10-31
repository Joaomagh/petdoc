package com.petdoc.dto.api.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para receber dados de alteração de senha
 */
public record ProfilePasswordDTO(
        @NotBlank(message = "Senha atual é obrigatória")
        String senhaAtual,

        @NotBlank(message = "Nova senha é obrigatória")
        @Size(min = 3, message = "A nova senha deve ter no mínimo 3 caracteres")
        String novaSenha
) {
}