package com.petdoc.dto.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record VacinaCadastroDTO(

        @NotBlank(message = "O nome da vacina é obrigatório.")
        String nomeVacina,

        @NotNull(message = "A data de aplicação é obrigatória.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataAplicacao,

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate dataReforco,

        @NotNull
        Long petId
) {
}