package com.petdoc.dto.api.dashboard;

/**
 * DTO para respostas de operações sobre Pet via API REST
 */
public record PetResponseDTO(
        boolean sucesso,
        String mensagem,
        PetDTO pet
) {
    public static PetResponseDTO sucesso(String mensagem, PetDTO pet) {
        return new PetResponseDTO(true, mensagem, pet);
    }

    public static PetResponseDTO erro(String mensagem) {
        return new PetResponseDTO(false, mensagem, null);
    }
}