package com.petdoc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI petDocOpenApi() {
        return new OpenAPI()
                .info(new Info().title("PetDoc API")
                        .description("Documentação da API REST do projeto PetDoc (TCC)")
                        .version("v1.0.0"));
    }
}