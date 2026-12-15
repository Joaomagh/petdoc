package com.petdoc.dto.api.pet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

@ValidVacinaCadastro
public record VacinaCadastroRequestDTO(
        Long vacinaModeloId, // ID da vacina do catálogo, ou null se for customizada

        String nomeCustomizado, // Nome customizado se vacinaModeloId for null

        @NotNull(message = "Data de aplicação é obrigatória")
        @PastOrPresent(message = "Data de aplicação não pode ser no futuro")
        LocalDate dataAplicacao,

        LocalDate dataReforco,

        String lote
) {
}
