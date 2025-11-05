package com.petdoc.dto.api.pet;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@ValidVacinaCadastro
public record VacinaCadastroRequestDTO(
        Long vacinaModeloId, // ID da vacina do catálogo, ou null se for customizada

        String nomeCustomizado, // Nome customizado se vacinaModeloId for null

        @NotNull(message = "Data de aplicação é obrigatória")
        LocalDate dataAplicacao,

        LocalDate dataReforco,

        String lote
) {
}