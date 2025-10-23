package com.petdoc.dto.api.pet;

public record VacinaResponseDTO(
        boolean sucesso,
        String mensagem,
        VacinaInfoDTO vacina
) {
    public static VacinaResponseDTO sucesso(String mensagem, VacinaInfoDTO vacina) {
        return new VacinaResponseDTO(true, mensagem, vacina);
    }

    public static VacinaResponseDTO erro(String mensagem) {
        return new VacinaResponseDTO(false, mensagem, null);
    }
}