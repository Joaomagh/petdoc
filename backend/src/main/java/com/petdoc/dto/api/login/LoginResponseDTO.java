package com.petdoc.dto.api.login;

/**
 * DTO para respostas de login via API REST
 */
public record LoginResponseDTO(
        boolean sucesso,
        String mensagem,
        String redirectUrl,
        DadosUsuarioDTO usuario
) {
    /**
     * @param demo true quando é uma conta temporária de visitante
     */
    public record DadosUsuarioDTO(
            String nome,
            String email,
            boolean demo
    ) {
        public static DadosUsuarioDTO de(com.petdoc.model.Tutor tutor) {
            return new DadosUsuarioDTO(tutor.getNome(), tutor.getEmail(), tutor.isDemo());
        }
    }
}