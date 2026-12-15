package com.petdoc.dto.api.pet;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = VacinaCadastroValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVacinaCadastro {
    String message() default "É necessário selecionar uma vacina do catálogo ou informar um nome customizado";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}