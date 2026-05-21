package com.petdoc.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petdoc.dto.api.profile.ProfileDataDTO;
import com.petdoc.dto.api.profile.ProfilePasswordDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import com.petdoc.security.UsuarioLogadoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProfileApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioLogadoService usuarioLogadoService;

    @MockBean
    private TutorRepository tutorRepository;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @Test
    @WithMockUser
    void testGetPerfil_Success() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@email.com");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);

        mockMvc.perform(get("/api/perfil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.dados.nome").value("João Silva"))
                .andExpect(jsonPath("$.dados.email").value("joao@email.com"));
    }

    @Test
    @WithMockUser
    void testGetPerfil_Unauthorized() throws Exception {
        when(usuarioLogadoService.getTutorAutenticado())
                .thenThrow(new RuntimeException("Usuário não autenticado"));

        mockMvc.perform(get("/api/perfil"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void testAtualizarDados_Success() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@email.com");

        ProfileDataDTO dto = new ProfileDataDTO("João Silva Atualizado", "joao.novo@email.com");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);
        when(tutorRepository.findByEmail("joao.novo@email.com")).thenReturn(Optional.empty());
        when(tutorRepository.save(any(Tutor.class))).thenReturn(tutor);

        mockMvc.perform(put("/api/perfil/dados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @WithMockUser
    void testAtualizarDados_EmailJaExiste() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setEmail("joao@email.com");

        Tutor outroTutor = new Tutor();
        outroTutor.setId(2L);
        outroTutor.setEmail("outro@email.com");

        ProfileDataDTO dto = new ProfileDataDTO("João Silva", "outro@email.com");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);
        when(tutorRepository.findByEmail("outro@email.com")).thenReturn(Optional.of(outroTutor));

        mockMvc.perform(put("/api/perfil/dados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testAlterarSenha_Success() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setSenha("$2a$10$encodedOldPassword");

        ProfilePasswordDTO dto = new ProfilePasswordDTO("senhaAntiga", "novaSenha");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);
        when(passwordEncoder.matches("senhaAntiga", tutor.getPassword())).thenReturn(true);
        when(passwordEncoder.encode("novaSenha")).thenReturn("$2a$10$encodedNewPassword");
        when(tutorRepository.save(any(Tutor.class))).thenReturn(tutor);

        mockMvc.perform(put("/api/perfil/senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @WithMockUser
    void testAlterarSenha_SenhaAtualIncorreta() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setSenha("$2a$10$encodedOldPassword");

        ProfilePasswordDTO dto = new ProfilePasswordDTO("senhaErrada", "novaSenha");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);
        when(passwordEncoder.matches("senhaErrada", tutor.getPassword())).thenReturn(false);

        mockMvc.perform(put("/api/perfil/senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void testAtualizarDados_ValidationErrors() throws Exception {
        // Envia campos em branco para forçar erro do @Valid
        ProfileDataDTO dto = new ProfileDataDTO("", "");

        mockMvc.perform(put("/api/perfil/dados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Erro de validação"));
    }

    @Test
    @WithMockUser
    void testAtualizarDados_Exception() throws Exception {
        ProfileDataDTO dto = new ProfileDataDTO("João", "joao@email.com");
        when(usuarioLogadoService.getTutorAutenticado()).thenThrow(new RuntimeException("DB Error"));

        mockMvc.perform(put("/api/perfil/dados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.sucesso").value(false));
    }

    @Test
    @WithMockUser
    void testAlterarSenha_ValidationErrors() throws Exception {
        // Envia campos em branco para forçar erro do @Valid
        ProfilePasswordDTO dto = new ProfilePasswordDTO("", "");

        mockMvc.perform(put("/api/perfil/senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Erro de validação"));
    }

    @Test
    @WithMockUser
    void testAlterarSenha_Exception() throws Exception {
        ProfilePasswordDTO dto = new ProfilePasswordDTO("senhaAntiga", "novaSenha");
        when(usuarioLogadoService.getTutorAutenticado()).thenThrow(new RuntimeException("Crypto Error"));

        mockMvc.perform(put("/api/perfil/senha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.sucesso").value(false));
    }
}
