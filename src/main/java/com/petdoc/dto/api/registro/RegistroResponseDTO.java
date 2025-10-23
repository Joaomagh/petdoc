package com.petdoc.dto.api.registro;

/**
 * DTO para resposta de registro via API REST
 */
public record RegistroResponseDTO(
        boolean sucesso,
        String mensagem,
        String redirectUrl
) {
}