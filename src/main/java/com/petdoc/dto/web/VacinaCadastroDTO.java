package com.petdoc.dto.web;

import java.time.LocalDate;

public record VacinaCadastroDTO(
        String nomeVacina,
        LocalDate dataAplicacao,
        LocalDate dataReforco,
        Long petId
) {
}