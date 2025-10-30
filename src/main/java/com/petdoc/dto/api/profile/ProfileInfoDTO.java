package com.petdoc.dto.api.profile;

import com.petdoc.model.Tutor;

/**
 * DTO para informações do perfil do usuário
 */
public record ProfileInfoDTO(
        String nome,
        String email
) {
    public static ProfileInfoDTO fromTutor(Tutor tutor) {
        return new ProfileInfoDTO(
                tutor.getNome(),
                tutor.getEmail()
        );
    }
}