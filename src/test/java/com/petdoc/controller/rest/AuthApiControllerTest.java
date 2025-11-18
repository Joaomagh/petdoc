package com.petdoc.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petdoc.TestMailConfig;
import com.petdoc.dto.api.login.LoginRequestDTO;
import com.petdoc.dto.api.registro.RegistroRequestDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for AuthApiController
 * Tests the complete HTTP request flow: Request -> Controller -> Response
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestMailConfig.class)
@Transactional
class AuthApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TutorRepository tutorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        tutorRepository.deleteAll();
    }

    @Test
    void testLogin_ComSucesso() throws Exception {
        // Arrange - cria um tutor no banco
        Tutor tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        tutorRepository.save(tutor);

        LoginRequestDTO loginRequest = new LoginRequestDTO("joao@example.com", "senha123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Login realizado com sucesso"))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard"))
                .andExpect(jsonPath("$.usuario.nome").value("João Silva"))
                .andExpect(jsonPath("$.usuario.email").value("joao@example.com"));
    }

    @Test
    void testLogin_ComSenhaInvalida() throws Exception {
        // Arrange
        Tutor tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        tutorRepository.save(tutor);

        LoginRequestDTO loginRequest = new LoginRequestDTO("joao@example.com", "senhaErrada");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Falha na autenticação"))
                .andExpect(jsonPath("$.mensagem").value("Email ou senha inválidos"));
    }

    @Test
    void testLogin_ComEmailInexistente() throws Exception {
        // Arrange
        LoginRequestDTO loginRequest = new LoginRequestDTO("inexistente@example.com", "senha123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Falha na autenticação"));
    }

    @Test
    void testLogin_ComCamposInvalidos() throws Exception {
        // Arrange - email vazio
        LoginRequestDTO loginRequest = new LoginRequestDTO("", "senha123");

        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"));
    }

    @Test
    void testRegistro_ComSucesso() throws Exception {
        // Arrange
        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
            "Maria Santos",
            "maria@example.com",
            "senha123"
        );

        // Act & Assert
        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registroRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value(containsString("Cadastro realizado com sucesso")))
                .andExpect(jsonPath("$.redirectUrl").value("/login"));
    }

    @Test
    void testRegistro_ComEmailDuplicado() throws Exception {
        // Arrange - cria um tutor primeiro
        Tutor tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        tutorRepository.save(tutor);

        // Tenta registrar com o mesmo email
        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
            "Outro Nome",
            "joao@example.com",
            "outraSenha"
        );

        // Act & Assert
        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registroRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro no cadastro"))
                .andExpect(jsonPath("$.mensagem").value(containsString("E-mail já cadastrado")));
    }

    @Test
    void testRegistro_ComCamposInvalidos() throws Exception {
        // Arrange - nome vazio
        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
            "",
            "maria@example.com",
            "senha123"
        );

        // Act & Assert
        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registroRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de validação"));
    }

    @Test
    void testCheckAuthStatus_SemAutenticacao() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Não autenticado"));
    }
}
