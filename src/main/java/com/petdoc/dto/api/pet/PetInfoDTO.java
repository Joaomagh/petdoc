package com.petdoc.dto.api.pet;

import com.petdoc.model.Pet;

import java.time.LocalDate;

public record PetInfoDTO(
        Long id,
        String nome,
        String especie,
        String raca,
        LocalDate dataNascimento,
        String idadeFormatada
) {
    public static PetInfoDTO fromPet(Pet pet) {
        return new PetInfoDTO(
                pet.getId(),
                pet.getNome(),
                pet.getEspecie(),
                pet.getRaca(),
                pet.getDataNascimento(),
                pet.getIdadeFormatada()
        );
    }
}