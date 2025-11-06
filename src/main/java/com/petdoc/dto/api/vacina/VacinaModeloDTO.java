package com.petdoc.dto.api.vacina;

import com.petdoc.model.VacinaModelo;

public record VacinaModeloDTO(
        Long id,
        String nome,
        String especie,
        String tipo,
        String descricao
) {
    public static VacinaModeloDTO fromVacinaModelo(VacinaModelo modelo) {
        return new VacinaModeloDTO(
                modelo.getId(),
                modelo.getNome(),
                modelo.getEspecie(),
                modelo.getTipo(),
                modelo.getDescricao()
        );
    }
}