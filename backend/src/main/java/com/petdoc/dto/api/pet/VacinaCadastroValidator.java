package com.petdoc.dto.api.pet;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VacinaCadastroValidator implements ConstraintValidator<ValidVacinaCadastro, VacinaCadastroRequestDTO> {

    @Override
    public boolean isValid(VacinaCadastroRequestDTO dto, ConstraintValidatorContext context) {
        if (dto == null) {
            return true;
        }

        boolean hasModeloId = dto.vacinaModeloId() != null;
        boolean hasNomeCustomizado = dto.nomeCustomizado() != null && !dto.nomeCustomizado().trim().isEmpty();

        return hasModeloId != hasNomeCustomizado;
    }
}