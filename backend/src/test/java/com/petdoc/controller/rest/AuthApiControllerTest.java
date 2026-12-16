package com.petdoc.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petdoc.TestMailConfig;
import com.petdoc.dto.api.login.LoginRequestDTO;
import com.petdoc.dto.api.registro.RegistroRequestDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.repository.PetRepository;
import com.petdoc.repository.TutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for AuthApiController.
 * Tests the complete HTTP request flow: Request -> Controller -> Response.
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
    private PetRepository petRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        petRepository.deleteAll();
        tutorRepository.deleteAll();
    }

    @Test
    void testLogin_ComSucesso() throws Exception {
        Tutor tutor = criarTutor("joao@example.com");
        criarPet(tutor, "Rex");

        LoginRequestDTO loginRequest = new LoginRequestDTO("joao@example.com", "senha123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.mensagem").value("Login realizado com sucesso"))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard"))
                .andExpect(jsonPath("$.usuario.nome").value("Jo\u00E3o Silva"))
                .andExpect(jsonPath("$.usuario.email").value("joao@example.com"))
                .andExpect(jsonPath("$.usuario.demo").value(false));
    }

    @Test
    void testLogin_ComSucessoESemPets_DeveRedirecionarParaOnboardingPrimeiroPet() throws Exception {
        criarTutor("primeiro.pet@example.com");

        LoginRequestDTO loginRequest = new LoginRequestDTO("primeiro.pet@example.com", "senha123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard?onboarding=primeiro-pet"))
                .andExpect(jsonPath("$.usuario.email").value("primeiro.pet@example.com"));
    }

    @Test
    void testLogin_ComSenhaInvalida() throws Exception {
        criarTutor("joao@example.com");

        LoginRequestDTO loginRequest = new LoginRequestDTO("joao@example.com", "senhaErrada");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Falha na autentica\u00E7\u00E3o"))
                .andExpect(jsonPath("$.mensagem").value("Email ou senha inv\u00E1lidos"));
    }

    @Test
    void testLogin_ComEmailInexistente() throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO("inexistente@example.com", "senha123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Falha na autentica\u00E7\u00E3o"));
    }

    @Test
    void testLogin_ComCamposInvalidos() throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO("", "senha123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de valida\u00E7\u00E3o"));
    }

    @Test
    void testRegistro_ComSucesso() throws Exception {
        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
                "Maria Santos",
                "maria@example.com",
                "senha123"
        );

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
        criarTutor("joao@example.com");

        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
                "Outro Nome",
                "joao@example.com",
                "outraSenha"
        );

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registroRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro no cadastro"))
                .andExpect(jsonPath("$.mensagem").value(containsString("E-mail j\u00E1 cadastrado")));
    }

    @Test
    void testRegistro_ComCamposInvalidos() throws Exception {
        RegistroRequestDTO registroRequest = new RegistroRequestDTO(
                "",
                "maria@example.com",
                "senha123"
        );

        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registroRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.erro").value("Erro de valida\u00E7\u00E3o"));
    }

    @Test
    void testCheckAuthStatus_SemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("N\u00E3o autenticado"));
    }

    @Test
    void testCheckAuthStatus_AutenticadoESemPets_DeveRedirecionarParaOnboardingPrimeiroPet() throws Exception {
        Tutor tutor = criarTutor("sem.pet@example.com");

        mockMvc.perform(get("/api/auth/status")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard?onboarding=primeiro-pet"))
                .andExpect(jsonPath("$.usuario.email").value("sem.pet@example.com"));
    }

    @Test
    void testCheckAuthStatus_AutenticadoComPet_DeveManterDashboardPadrao() throws Exception {
        Tutor tutor = criarTutor("com.pet@example.com");
        criarPet(tutor, "Luna");

        mockMvc.perform(get("/api/auth/status")
                        .with(user(tutor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard"))
                .andExpect(jsonPath("$.usuario.email").value("com.pet@example.com"));
    }

    private Tutor criarTutor(String email) {
        Tutor tutor = new Tutor();
        tutor.setNome("Jo\u00E3o Silva");
        tutor.setEmail(email);
        tutor.setSenha(passwordEncoder.encode("senha123"));
        tutor.setRole("USER");
        return tutorRepository.save(tutor);
    }

    private void criarPet(Tutor tutor, String nome) {
        Pet pet = new Pet();
        pet.setNome(nome);
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.now().minusYears(2));
        pet.setTutor(tutor);
        petRepository.save(pet);
    }

    @Test
    void testDemo_CriaContaDeVisitanteEIniciaSessao() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/api/auth/demo").header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true))
                .andExpect(jsonPath("$.redirectUrl").value("/dashboard"))
                .andExpect(jsonPath("$.usuario.nome").value("Visitante"))
                .andExpect(jsonPath("$.usuario.demo").value(true))
                .andExpect(jsonPath("$.usuario.email").value(endsWith("@demo.petdoc.invalid")))
                .andReturn().getRequest().getSession(false);

        // A sessão criada já dá acesso ao app, com os dados de exemplo
        mockMvc.perform(get("/api/dashboard").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.totalPets").value(3))
                .andExpect(jsonPath("$.kpis.vacinasDadas").value(9));

        mockMvc.perform(get("/api/auth/status").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.demo").value(true));
    }

    @Test
    void testDemo_CadaVisitanteGanhaContaPropria() throws Exception {
        mockMvc.perform(post("/api/auth/demo").header("X-Requested-With", "XMLHttpRequest")).andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/demo").header("X-Requested-With", "XMLHttpRequest")).andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertEquals(2, tutorRepository.countByDemoTrue());
    }

    @Autowired
    private com.petdoc.service.DemoService demoService;

    @Autowired
    private com.petdoc.security.DemoRateLimiter demoRateLimiter;

    @Test
    void testDemo_SemHeaderDoApp_Retorna403() throws Exception {
        mockMvc.perform(post("/api/auth/demo"))
                .andExpect(status().isForbidden());

        org.junit.jupiter.api.Assertions.assertEquals(0, tutorRepository.countByDemoTrue());
    }

    @Test
    void testDemo_SessaoDemoExpiraJuntoComAConta() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(demo())
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        org.junit.jupiter.api.Assertions.assertEquals(24 * 3600, session.getMaxInactiveInterval());
    }

    @Test
    void testDemo_QuemJaEstaNaDemoContinuaNaMesmaConta() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(demo())
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mockMvc.perform(demo().session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.demo").value(true));

        org.junit.jupiter.api.Assertions.assertEquals(1, tutorRepository.countByDemoTrue());
    }

    @Test
    void testDemo_LimitePorIp_Retorna429() throws Exception {
        Object limiteOriginal = org.springframework.test.util.ReflectionTestUtils.getField(demoRateLimiter, "maxPorIpPorHora");
        org.springframework.test.util.ReflectionTestUtils.setField(demoRateLimiter, "maxPorIpPorHora", 2);
        try {
            String ip = "203.0.113.77";
            mockMvc.perform(demo().with(r -> { r.setRemoteAddr(ip); return r; })).andExpect(status().isOk());
            mockMvc.perform(demo().with(r -> { r.setRemoteAddr(ip); return r; })).andExpect(status().isOk());
            mockMvc.perform(demo().with(r -> { r.setRemoteAddr(ip); return r; }))
                    .andExpect(status().isTooManyRequests());

            // Outro IP não é afetado
            mockMvc.perform(demo().with(r -> { r.setRemoteAddr("203.0.113.78"); return r; }))
                    .andExpect(status().isOk());
        } finally {
            org.springframework.test.util.ReflectionTestUtils.setField(demoRateLimiter, "maxPorIpPorHora", limiteOriginal);
        }
    }

    @Test
    void testDemo_ContaApagadaEncerraASessao() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(demo())
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        org.springframework.test.util.ReflectionTestUtils.setField(demoService, "validadeHoras", -1L);
        try {
            demoService.limparContasExpiradas();
        } finally {
            org.springframework.test.util.ReflectionTestUtils.setField(demoService, "validadeHoras", 24L);
        }

        mockMvc.perform(get("/api/dashboard").session(session))
                .andExpect(status().isUnauthorized());
        org.junit.jupiter.api.Assertions.assertTrue(session.isInvalid());
    }

    @Test
    void testStatus_ContaRemovidaRetorna401() throws Exception {
        Tutor tutor = criarTutor("sumiu@example.com");
        MockHttpSession session = (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequestDTO("sumiu@example.com", "senha123"))))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        tutorRepository.delete(tutor);
        tutorRepository.flush();

        mockMvc.perform(get("/api/auth/status").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testLogin_DepoisDaDemoVoltaAoTimeoutPadrao() throws Exception {
        criarTutor("depois.da.demo@example.com");
        MockHttpSession session = (MockHttpSession) mockMvc.perform(demo())
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
        int timeoutDemo = session.getMaxInactiveInterval();

        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequestDTO("depois.da.demo@example.com", "senha123"))))
                .andExpect(status().isOk());

        org.junit.jupiter.api.Assertions.assertNotEquals(timeoutDemo, session.getMaxInactiveInterval());
    }

    @Test
    void testLogin_TrocaOIdDaSessaoExistente() throws Exception {
        criarTutor("fixacao@example.com");
        MockHttpSession sessaoAnterior = new MockHttpSession();
        String idAnterior = sessaoAnterior.getId();

        String idNovo = mockMvc.perform(post("/api/auth/login")
                        .session(sessaoAnterior)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequestDTO("fixacao@example.com", "senha123"))))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false).getId();

        org.junit.jupiter.api.Assertions.assertNotEquals(idAnterior, idNovo);
    }

    @Test
    void testDemo_NaoPodeAlterarDadosDoPerfil() throws Exception {
        MockHttpSession session = (MockHttpSession) mockMvc.perform(demo())
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/perfil/dados")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outra Pessoa\",\"email\":\"alguem.real@example.com\"}"))
                .andExpect(status().isForbidden());

        org.junit.jupiter.api.Assertions.assertTrue(tutorRepository.findByEmail("alguem.real@example.com").isEmpty());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder demo() {
        return post("/api/auth/demo").header("X-Requested-With", "XMLHttpRequest");
    }
}
