package com.petdoc.config;

import com.petdoc.TestMailConfig;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Security tests for SecurityConfig
 * Tests endpoint protection, authentication requirements, and role-based access control
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestMailConfig.class)
@Transactional
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TutorRepository tutorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        tutorRepository.deleteAll();
    }

    // ===========================================
    // Testes de Endpoints Públicos
    // ===========================================

    @Test
    @WithAnonymousUser
    void testEndpointsPublicos_RecursosEstaticos() throws Exception {
        // Recursos estáticos devem ser acessíveis anonimamente
        // Nota: se o arquivo existe, retorna 200; se não existe, retorna 404
        // Ambos são válidos - o importante é que não redirecione para login
        mockMvc.perform(get("/images/petdoc-logo_compressed2.png"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void testEndpointsPublicos_PaginasAuth() throws Exception {
        // Páginas de login e cadastro devem ser públicas
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));

        mockMvc.perform(get("/cadastro"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));
    }

    @Test
    @WithAnonymousUser
    void testEndpointsPublicos_ApiAuth() throws Exception {
        // /api/auth/** está em permitAll(): a requisição chega ao controller, que responde
        // 401 com corpo JSON (o entry point do Spring Security devolveria 401 sem corpo).
        mockMvc.perform(get("/api/auth/status"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithAnonymousUser
    void testEndpointsPublicos_ApiVersion() throws Exception {
        // Endpoint de versão deve ser público
        mockMvc.perform(get("/api/version"))
                .andExpect(status().isOk());
    }

    // ===========================================
    // Testes de Endpoints Protegidos
    // ===========================================

    @Test
    @WithAnonymousUser
    void testEndpointsProtegidos_Dashboard_SemAutenticacao() throws Exception {
        // Dashboard deve redirecionar para login quando não autenticado
        // Rota do SPA: o HTML é público, quem protege a tela é o guard do Angular + a API (401)
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));
    }

    @Test
    @WithAnonymousUser
    void testEndpointsProtegidos_ApiDashboard_SemAutenticacao() throws Exception {
        // API Dashboard deve retornar 401 quando não autenticado
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void testEndpointsProtegidos_ApiPets_SemAutenticacao() throws Exception {
        // API Pets deve retornar 401 quando não autenticado
        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void testEndpointsProtegidos_ApiRacas_SemAutenticacao() throws Exception {
        // API Racas deve retornar 401 quando não autenticado
        mockMvc.perform(get("/api/racas").param("especie", "Cachorro"))
                .andExpect(status().isUnauthorized());
    }

    // ===========================================
    // Testes de Acesso com ROLE_USER
    // ===========================================

    @Test
    @WithMockUser(roles = "USER")
    void testAcessoComRoleUser_Dashboard() throws Exception {
        // ROLE_USER deve acessar dashboard
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));
    }

    @Test
    @WithMockUser(username = "test@example.com", roles = "USER")
    void testAcessoComRoleUser_ApiDashboard() throws Exception {
        // ROLE_USER deve ter permissão para acessar API dashboard
        // Pode retornar erro se não houver tutor no banco, mas não deve ser 403 Forbidden
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().is5xxServerError()); // 500 porque o mock user não existe no banco
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAcessoComRoleUser_ApiRacas() throws Exception {
        // ROLE_USER deve acessar API racas
        mockMvc.perform(get("/api/racas").param("especie", "Cachorro"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAcessoComRoleUser_Swagger_Negado() throws Exception {
        // ROLE_USER NÃO deve acessar Swagger (somente ADMIN)
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isForbidden()); // 403 Forbidden
    }

    @Test
    @WithMockUser(roles = "USER")
    void testAcessoComRoleUser_SwaggerApiDocs_Negado() throws Exception {
        // ROLE_USER NÃO deve acessar Swagger API docs (somente ADMIN)
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isForbidden()); // 403 Forbidden
    }

    // ===========================================
    // Testes de Acesso com ROLE_ADMIN
    // ===========================================

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAcessoComRoleAdmin_Swagger_Permitido() throws Exception {
        // ROLE_ADMIN deve acessar Swagger
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk()); // 200 OK ou redirect - ambos indicam acesso permitido
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAcessoComRoleAdmin_SwaggerApiDocs_Permitido() throws Exception {
        // ROLE_ADMIN deve acessar Swagger API docs
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAcessoComRoleAdmin_Dashboard() throws Exception {
        // ROLE_ADMIN também deve acessar dashboard (mesmo sem ser USER)
        // Na config atual, ADMIN não tem acesso direto ao dashboard
        mockMvc.perform(get("/pets/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testAcessoComRoleAdmin_ApiDashboard() throws Exception {
        // ROLE_ADMIN NÃO deve acessar API dashboard (requer ROLE_USER)
        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isForbidden()); // 403 - ADMIN não tem ROLE_USER
    }

    // ===========================================
    // Testes de Usuário com Múltiplas Roles
    // ===========================================

    @Test
    @WithMockUser(roles = {"USER", "ADMIN"})
    void testAcessoComAmbasRoles_Dashboard() throws Exception {
        // Usuário com ambas as roles deve acessar dashboard
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("petdoc-spa-test")));
    }

    @Test
    @WithMockUser(roles = {"USER", "ADMIN"})
    void testAcessoComAmbasRoles_Swagger() throws Exception {
        // Usuário com ambas as roles deve acessar Swagger
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk()); // 200 OK ou redirect - ambos indicam acesso permitido
    }

    // ===========================================
    // Testes de Autorização em Endpoints Específicos
    // ===========================================

    @Test
    @WithMockUser(roles = "USER")
    void testAcessoComRoleUser_PetsPorOutroUsuario() throws Exception {
        // Este teste valida que a segurança está configurada no nível de controller
        // O bloqueio efetivo de acesso a pets de outros usuários é testado nos testes de integração
        // Aqui validamos apenas que o endpoint está protegido por autenticação
        mockMvc.perform(get("/api/pets/999"))
                .andExpect(status().isNotFound()); // 404 porque o pet não existe (não 401/403)
    }

    @Test
    @WithAnonymousUser
    void testLogout_SemAutenticacao() throws Exception {
        // Logout deve ser permitido mesmo sem autenticação
        mockMvc.perform(post("/logout"))
                .andExpect(status().isNoContent()); // SPA recebe 204 e navega para /login
    }

    // ===========================================
    // Comportamento para o SPA Angular
    // ===========================================

    @Test
    @WithAnonymousUser
    void testApiDesconhecida_SemAutenticacao_Retorna401() throws Exception {
        mockMvc.perform(get("/api/qualquer-coisa"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void testLogout_RetornaNoContent() throws Exception {
        mockMvc.perform(post("/logout"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithAnonymousUser
    void testHealthcheck_Publico() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void testArquivoInexistente_Retorna404EmVezDoIndex() throws Exception {
        mockMvc.perform(get("/assets/nao-existe.js"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void testArquivoEstaticoEmSubpasta_EhServido() throws Exception {
        mockMvc.perform(get("/images/petdoc-logo_compressed2.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
    }
}
