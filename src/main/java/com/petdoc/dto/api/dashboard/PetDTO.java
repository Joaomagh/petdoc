package com.petdoc.dto.api.dashboard;

import com.petdoc.model.Pet;
import java.time.LocalDate;

/**
 * DTO para representar um Pet na API REST do Dashboard
 */
public record PetDTO(
        Long id,
        String nome,
        String especie,
        String raca,
        LocalDate dataNascimento,
        String idadeFormatada
) {
    public static PetDTO fromEntity(Pet pet) {
        return new PetDTO(
                pet.getId(),
                pet.getNome(),
                pet.getEspecie(),
                pet.getRaca(),
                pet.getDataNascimento(),
                pet.getIdadeFormatada()
        );
    }
}