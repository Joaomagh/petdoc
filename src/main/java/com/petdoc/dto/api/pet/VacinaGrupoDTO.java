package com.petdoc.dto.api.pet;

import java.util.List;

public record VacinaGrupoDTO(
        String key,
        String nomeVacina,
        int totalDoses,
        String statusGrupo,
        VacinaInfoDTO proximaDose,
        List<VacinaInfoDTO> doses
) {
}
