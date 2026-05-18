package com.petdoc.dto.api.pet;

import com.petdoc.model.Pet;
import java.util.List;

public record PetDetalhesDTO(
        PetInfoDTO pet,
        List<VacinaInfoDTO> vacinas,
        List<VacinaGrupoDTO> vacinaGroups,
        String tutorNome
) {
    public static PetDetalhesDTO fromPet(Pet pet,
                                         List<VacinaInfoDTO> vacinas,
                                         List<VacinaGrupoDTO> vacinaGroups,
                                         String tutorNome) {
        return new PetDetalhesDTO(
                PetInfoDTO.fromPet(pet),
                vacinas,
                vacinaGroups,
                tutorNome
        );
    }
}
