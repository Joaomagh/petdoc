package com.petdoc.dto.api.pet;

import com.petdoc.model.Vacina;

import java.time.LocalDate;

public record VacinaInfoDTO(
        Long id,
        String nomeVacina, // Nome completo da vacina (do modelo ou customizado)
        LocalDate dataAplicacao,
        LocalDate dataReforco,
        LocalDate dataConclusaoReforco,
        String lote,
        Long vacinaModeloId, // ID do modelo, se houver
        String nomeCustomizado, // Nome customizado, se houver
        String statusReforco,
        boolean podeConcluirReforco
) {
    public static VacinaInfoDTO fromVacina(Vacina vacina) {
        String statusReforco = vacina.getDataReforco() == null ? "SEM_REFORCO" : "PENDENTE";
        return fromVacina(vacina, statusReforco, "PENDENTE".equals(statusReforco), null);
    }

    public static VacinaInfoDTO fromVacina(Vacina vacina,
                                           String statusReforco,
                                           boolean podeConcluirReforco,
                                           LocalDate dataConclusaoReforco) {
        return new VacinaInfoDTO(
                vacina.getId(),
                vacina.getNomeVacinaCompleto(),
                vacina.getDataAplicacao(),
                vacina.getDataReforco(),
                dataConclusaoReforco,
                vacina.getLote(),
                vacina.getVacinaModelo() != null ? vacina.getVacinaModelo().getId() : null,
                vacina.getNomeCustomizado(),
                statusReforco,
                podeConcluirReforco
        );
    }
}
