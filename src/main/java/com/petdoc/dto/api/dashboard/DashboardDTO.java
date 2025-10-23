package com.petdoc.dto.api.dashboard;

import java.util.List;

/**
 * DTO para representar os dados do Dashboard na API REST
 */
public record DashboardDTO(
        List<PetDTO> pets,
        KPIsDTO kpis,
        String tutorNome
) {
    public record KPIsDTO(
            int totalPets,
            int vacinasDadas,
            int vacinasVencidas,
            int visitasMarcadas
    ) {}
}