package com.petdoc.dto.api.dashboard;

import jakarta.validation.constraints.NotBlank;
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
        LocalDate dataNascimento
) {}