package com.petdoc.dto.web;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RacaDTO(
        @JsonProperty("name")
        String nome
) {}