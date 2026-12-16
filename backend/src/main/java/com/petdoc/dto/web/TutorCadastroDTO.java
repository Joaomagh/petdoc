package com.petdoc.dto.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO COMPARTILHADO - Usado tanto pela arquitetura legada quanto moderna
 * 
 * ORIGEM: Era Thymeleaf (Renderização Server-Side)
 * Este DTO era usado para receber dados de formulários HTML tradicionais
 * processados pelos controllers web (@Controller) com Thymeleaf.
 * 
 * USO ATUAL: Arquitetura Moderna (Angular + API REST)
 * Este DTO ainda é usado pelo AuthApiController.registro() que recebe RegistroRequestDTO
 * e converte para TutorCadastroDTO antes de chamar TutorService.cadastrar().
 * 
 * NOTA: Este é um dos poucos DTOs "web" que ainda é usado ativamente,
 * pois TutorService.cadastrar() foi mantido com esta assinatura para
 * evitar mudanças em cascata no service layer.
 * 
 * Mantido ativo para compatibilidade entre camadas.
 */
public record   TutorCadastroDTO(
        @NotBlank(message = "O nome é obrigatório")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "Formato de e-mail inválido")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, message = "A senha deve ter no mínimo 8 caracteres")
        String senha
) {
}