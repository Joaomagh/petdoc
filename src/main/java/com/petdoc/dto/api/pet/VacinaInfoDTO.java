package com.petdoc.dto.api.pet;

import com.petdoc.model.Vacina;

import java.time.LocalDate;

public record VacinaInfoDTO(
        Long id,
        String nomeVacina, // Nome completo da vacina (do modelo ou customizado)
        LocalDate dataAplicacao,
        LocalDate dataReforco,
        String lote,
        Long vacinaModeloId, // ID do modelo, se houver
        String nomeCustomizado // Nome customizado, se houver
) {
    public static VacinaInfoDTO fromVacina(Vacina vacina) {
        return new VacinaInfoDTO(
                vacina.getId(),
                vacina.getNomeVacinaCompleto(),
                vacina.getDataAplicacao(),
                vacina.getDataReforco(),
                vacina.getLote(),
                vacina.getVacinaModelo() != null ? vacina.getVacinaModelo().getId() : null,
                vacina.getNomeCustomizado()
        );
    }
}