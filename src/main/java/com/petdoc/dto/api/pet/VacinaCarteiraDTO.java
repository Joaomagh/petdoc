package com.petdoc.dto.api.pet;

import com.petdoc.model.Vacina;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record VacinaCarteiraDTO(
        String nomeVacina,
        String dataAplicacao,
        String dataReforco,
        String lote,
        String status  // "EM_DIA", "VENCIDA", "PROXIMA"
) {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static VacinaCarteiraDTO fromVacina(Vacina vacina) {
        String dataAplicacaoFormatted = vacina.getDataAplicacao() != null
                ? vacina.getDataAplicacao().format(DATE_FORMATTER)
                : "Não informada";

        String dataReforcoFormatted = vacina.getDataReforco() != null
                ? vacina.getDataReforco().format(DATE_FORMATTER)
                : "Não agendado";

        String status = calcularStatus(vacina.getDataReforco());
        String loteInfo = vacina.getLote() != null && !vacina.getLote().isEmpty()
                ? vacina.getLote()
                : "Não informado";

        return new VacinaCarteiraDTO(
                vacina.getNomeVacinaCompleto(),
                dataAplicacaoFormatted,
                dataReforcoFormatted,
                loteInfo,
                status
        );
    }

    public static String calcularStatus(LocalDate dataReforco) {
        if (dataReforco == null) {
            return "EM_DIA";
        }

        LocalDate hoje = LocalDate.now();
        LocalDate trintaDiasDepois = hoje.plusDays(30);

        if (dataReforco.isBefore(hoje)) {
            return "VENCIDA";
        } else if (!dataReforco.isAfter(trintaDiasDepois)) {
            return "PROXIMA";
        } else {
            return "EM_DIA";
        }
    }
}
