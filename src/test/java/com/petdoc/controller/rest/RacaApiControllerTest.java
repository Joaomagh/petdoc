package com.petdoc.controller.rest;

import com.petdoc.TestMailConfig;
import com.petdoc.model.Raca;
import com.petdoc.model.Tutor;
import com.petdoc.repository.RacaRepository;
import com.petdoc.repository.TutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for RacaApiController
 * Tests breed listing endpoint
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestMailConfig.class)
@Transactional
class RacaApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RacaRepository racaRepository;

    @Autowired
    private TutorRepository tutorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Tutor tutor;

    @BeforeEach
    void setUp() {
        tutorRepository.deleteAll();

        // Cria um tutor para os testes
        tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        tutor = tutorRepository.save(tutor);

        // Raças já estão populadas pelo Flyway migration V2__Populate_Raca_Table.sql
    }

    @Test
    void testGetRacasPorEspecie_Cachorro() throws Exception {
        // Act & Assert - Flyway populates many Cachorro breeds including Labrador Retriever and Poodle
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Cachorro")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(10)))) // Many breeds populated by Flyway
                .andExpect(jsonPath("$[*].name", hasItem("Labrador Retriever")))
                .andExpect(jsonPath("$[*].name", hasItem("Poodle")));
    }

    @Test
    void testGetRacasPorEspecie_Gato() throws Exception {
        // Act & Assert - Flyway populates many Gato breeds including Persa and Siamês
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Gato")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(10)))) // Many breeds populated by Flyway
                .andExpect(jsonPath("$[*].name", hasItem("Persa")))
                .andExpect(jsonPath("$[*].name", hasItem("Siamês")));
    }

    @Test
    void testGetRacasPorEspecie_EspecieNaoExistente() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Pássaro")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetRacasPorEspecie_SemAutenticacao() throws Exception {
        // Act & Assert - este endpoint requer autenticação conforme SecurityConfig
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Cachorro"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetRacasPorEspecie_ViraLataPrimeiraOpcao_Cachorro() throws Exception {
        // Act & Assert - "Vira-lata (SRD)" deve ser a primeira opção
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Cachorro")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Vira-lata (SRD)"));
    }

    @Test
    void testGetRacasPorEspecie_ViraLataPrimeiraOpcao_Gato() throws Exception {
        // Act & Assert - "Vira-lata (SRD)" deve ser a primeira opção para gatos também
        mockMvc.perform(get("/api/racas")
                        .param("especie", "Gato")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Vira-lata (SRD)"));
    }
}