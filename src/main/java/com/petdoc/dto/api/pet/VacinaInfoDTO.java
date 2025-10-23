package com.petdoc.dto.api.pet;

import com.petdoc.model.Vacina;

import java.time.LocalDate;

public record VacinaInfoDTO(
        Long id,
        String nomeVacina,
        LocalDate dataAplicacao,
        LocalDate dataReforco
) {
    public static VacinaInfoDTO fromVacina(Vacina vacina) {
        return new VacinaInfoDTO(
                vacina.getId(),
                vacina.getNomeVacina(),
                vacina.getDataAplicacao(),
                vacina.getDataReforco()
        );
    }
}