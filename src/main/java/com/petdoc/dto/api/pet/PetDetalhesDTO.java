package com.petdoc.dto.api.pet;

import com.petdoc.model.Pet;
import com.petdoc.model.Vacina;

import java.util.List;

public record PetDetalhesDTO(
        PetInfoDTO pet,
        List<VacinaInfoDTO> vacinas,
        String tutorNome
) {
    public static PetDetalhesDTO fromPet(Pet pet, List<Vacina> vacinas, String tutorNome) {
        return new PetDetalhesDTO(
                PetInfoDTO.fromPet(pet),
                vacinas.stream().map(VacinaInfoDTO::fromVacina).toList(),
                tutorNome
        );
    }
}