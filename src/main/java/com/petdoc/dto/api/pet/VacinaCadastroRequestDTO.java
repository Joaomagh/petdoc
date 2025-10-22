package com.petdoc.dto.api.pet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record VacinaCadastroRequestDTO(
        @NotBlank(message = "Nome da vacina é obrigatório")
        String nomeVacina,

        @NotNull(message = "Data de aplicação é obrigatória")
        LocalDate dataAplicacao,

        LocalDate dataReforco
) {
}