package com.petdoc.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petdoc.TestMailConfig;
import com.petdoc.dto.api.dashboard.PetCadastroRequestDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.repository.PetRepository;
import com.petdoc.repository.TutorRepository;
import com.petdoc.repository.VacinaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for DashboardApiController
 * Tests CRUD operations with proper HTTP status codes and JSON responses
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestMailConfig.class)
@Transactional
class DashboardApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TutorRepository tutorRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private VacinaRepository vacinaRepository;

    private Tutor tutor;

    @BeforeEach
    void setUp() {
        vacinaRepository.deleteAll();
        petRepository.deleteAll();
        tutorRepository.deleteAll();

        // Cria um tutor para os testes
        tutor = new Tutor();
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        tutor = tutorRepository.save(tutor);
    }

    @Test
    void testGetDashboard_ComAutenticacao() throws Exception {
        // Arrange - cria um pet
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.now().minusYears(2));
        pet.setTutor(tutor);
        petRepository.save(pet);

        // Act & Assert
        mockMvc.perform(get("/api/dashboard")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pets", hasSize(1)))
                .andExpect(jsonPath("$.pets[0].nome").value("Rex"))
                .andExpect(jsonPath("$.pets[0].especie").value("Cachorro"))
                .andExpect(jsonPath("$.kpis.totalPets").value(1))
                .andExpect(jsonPath("$.tutorNome").value("João Silva"));
    }

    @Test
    void testGetDashboard_DeveIgnorarReforcoJaConcluidoNosKpisEDadosDoPet() throws Exception {
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.now().minusYears(2));
        pet.setTutor(tutor);
        pet = petRepository.save(pet);

        Vacina doseOriginal = new Vacina();
        doseOriginal.setPet(pet);
        doseOriginal.setNomeCustomizado("Giardia");
        doseOriginal.setDataAplicacao(LocalDate.now().minusMonths(2));
        doseOriginal.setDataReforco(LocalDate.now().minusDays(10));
        doseOriginal.setLote("L1");
        vacinaRepository.save(doseOriginal);

        Vacina reforcoAplicado = new Vacina();
        reforcoAplicado.setPet(pet);
        reforcoAplicado.setNomeCustomizado("Giardia");
        reforcoAplicado.setDataAplicacao(LocalDate.now().minusDays(1));
        reforcoAplicado.setDataReforco(null);
        reforcoAplicado.setLote("L2");
        vacinaRepository.save(reforcoAplicado);

        mockMvc.perform(get("/api/dashboard")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.totalPets").value(1))
                .andExpect(jsonPath("$.kpis.vacinasDadas").value(2))
                .andExpect(jsonPath("$.kpis.vacinasVencidas").value(0))
                .andExpect(jsonPath("$.kpis.visitasMarcadas").value(0))
                .andExpect(jsonPath("$.pets[0].totalVacinas").value(2))
                .andExpect(jsonPath("$.pets[0].vacinasVencidas").value(0))
                .andExpect(jsonPath("$.pets[0].vacinasProximas").value(0));
    }

    @Test
    void testGetDashboard_SemAutenticacao() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCriarPet_ComSucesso() throws Exception {
        // Arrange
        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Totó",
                "Cachorro",
                "Poodle",
                LocalDate.now().minusYears(1)
        );

        // Act & Assert
        mockMvc.perform(post("/api/dashboard/pets")
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Pet cadastrado com sucesso!"))
                .andExpect(jsonPath("$.pet.nome").value("Totó"))
                .andExpect(jsonPath("$.pet.especie").value("Cachorro"));
    }

    @Test
    void testCriarPet_SemAutenticacao() throws Exception {
        // Arrange
        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Totó",
                "Cachorro",
                "Poodle",
                LocalDate.now().minusYears(1)
        );

        // Act & Assert - sem autenticação deve retornar 401
        mockMvc.perform(post("/api/dashboard/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testAtualizarPet_ComSucesso() throws Exception {
        // Arrange - cria um pet primeiro
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.now().minusYears(2));
        pet.setTutor(tutor);
        pet = petRepository.save(pet);

        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Rex Atualizado",
                "Cachorro",
                "Golden Retriever",
                LocalDate.now().minusYears(2)
        );

        // Act & Assert
        mockMvc.perform(put("/api/dashboard/pets/" + pet.getId())
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Pet atualizado com sucesso!"))
                .andExpect(jsonPath("$.pet.nome").value("Rex Atualizado"))
                .andExpect(jsonPath("$.pet.raca").value("Golden Retriever"));
    }

    @Test
    void testAtualizarPet_PetNaoEncontrado() throws Exception {
        // Arrange
        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Rex",
                "Cachorro",
                "Labrador",
                LocalDate.now().minusYears(2)
        );

        // Act & Assert
        mockMvc.perform(put("/api/dashboard/pets/999")
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.sucesso").value(false))
                .andExpect(jsonPath("$.mensagem").value("Pet não encontrado"));
    }

    @Test
    void testAtualizarPet_SemPermissao() throws Exception {
        // Arrange - cria outro tutor e um pet dele
        Tutor outroTutor = new Tutor();
        outroTutor.setNome("Maria Santos");
        outroTutor.setEmail("maria@example.com");
        outroTutor.setSenha(passwordEncoder.encode("senha123"));
        outroTutor.setRole("USER");
        outroTutor = tutorRepository.save(outroTutor);

        Pet petDeOutroTutor = new Pet();
        petDeOutroTutor.setNome("Mimi");
        petDeOutroTutor.setEspecie("Gato");
        petDeOutroTutor.setRaca("Persa");
        petDeOutroTutor.setDataNascimento(LocalDate.now().minusYears(1));
        petDeOutroTutor.setTutor(outroTutor);
        petDeOutroTutor = petRepository.save(petDeOutroTutor);

        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Mimi Atualizado",
                "Gato",
                "Persa",
                LocalDate.now().minusYears(1)
        );

        // Act & Assert - tutor original tentando atualizar pet de outro tutor
        mockMvc.perform(put("/api/dashboard/pets/" + petDeOutroTutor.getId())
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.sucesso").value(false))
                .andExpect(jsonPath("$.mensagem").value(containsString("permissão")));
    }

    @Test
    void testExcluirPet_ComSucesso() throws Exception {
        // Arrange
        Pet pet = new Pet();
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.now().minusYears(2));
        pet.setTutor(tutor);
        pet = petRepository.save(pet);

        // Act & Assert
        mockMvc.perform(delete("/api/dashboard/pets/" + pet.getId())
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Pet excluído com sucesso!"));
    }

    @Test
    void testExcluirPet_SemPermissao() throws Exception {
        // Arrange - cria outro tutor e um pet dele
        Tutor outroTutor = new Tutor();
        outroTutor.setNome("Maria Santos");
        outroTutor.setEmail("maria@example.com");
        outroTutor.setSenha(passwordEncoder.encode("senha123"));
        outroTutor.setRole("USER");
        outroTutor = tutorRepository.save(outroTutor);

        Pet petDeOutroTutor = new Pet();
        petDeOutroTutor.setNome("Mimi");
        petDeOutroTutor.setEspecie("Gato");
        petDeOutroTutor.setTutor(outroTutor);
        petDeOutroTutor = petRepository.save(petDeOutroTutor);

        // Act & Assert
        mockMvc.perform(delete("/api/dashboard/pets/" + petDeOutroTutor.getId())
                        .with(user(tutor)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.sucesso").value(false))
                .andExpect(jsonPath("$.mensagem").value(containsString("permissão")));
    }

    @Test
    void testCriarPet_SemDataNascimento_DeveRetornarErro() throws Exception {
        // Arrange - cria DTO sem data de nascimento
        String petJson = """
            {
                "nome": "Totó",
                "especie": "Cachorro",
                "raca": "Poodle"
            }
            """;

        // Act & Assert - deve retornar erro de validação
        mockMvc.perform(post("/api/dashboard/pets")
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(petJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCriarPet_ComDataNascimentoFutura_DeveRetornarErro() throws Exception {
        // Arrange - cria DTO com data de nascimento futura
        LocalDate dataFutura = LocalDate.now().plusDays(1);
        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Totó",
                "Cachorro",
                "Poodle",
                dataFutura
        );

        // Act & Assert - deve retornar erro de validação
        mockMvc.perform(post("/api/dashboard/pets")
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCriarPet_ComRacaPersonalizada_DevePermitir() throws Exception {
        // Arrange - cria DTO com raça personalizada (não cadastrada)
        PetCadastroRequestDTO petDTO = new PetCadastroRequestDTO(
                "Buddy",
                "Cachorro",
                "Minha Raça Especial",
                LocalDate.now().minusYears(2)
        );

        // Act & Assert - deve permitir salvar com raça personalizada
        mockMvc.perform(post("/api/dashboard/pets")
                        .with(user(tutor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(petDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.pet.raca").value("Minha Raça Especial"));
    }
}
