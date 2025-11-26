package com.petdoc.dto.api.dashboard;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;

/**
 * DTO para criação/atualização de Pet via API REST
 */
public record PetCadastroRequestDTO(
        @NotBlank(message = "Nome do pet é obrigatório")
        String nome,

        @NotBlank(message = "Espécie é obrigatória")
        String especie,

        String raca,

        @NotNull(message = "Data de nascimento é obrigatória")
        @PastOrPresent(message = "A data de nascimento não pode ser no futuro")
        LocalDate dataNascimento
) {}