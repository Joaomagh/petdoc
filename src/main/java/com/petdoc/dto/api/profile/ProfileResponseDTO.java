package com.petdoc.dto.api.profile;

/**
 * DTO para resposta de operações do perfil
 */
public record ProfileResponseDTO(
        boolean sucesso,
        String mensagem,
        ProfileInfoDTO dados
) {
    public static ProfileResponseDTO sucesso(String mensagem, ProfileInfoDTO dados) {
        return new ProfileResponseDTO(true, mensagem, dados);
    }
    
    public static ProfileResponseDTO erro(String mensagem) {
        return new ProfileResponseDTO(false, mensagem, null);
    }
}