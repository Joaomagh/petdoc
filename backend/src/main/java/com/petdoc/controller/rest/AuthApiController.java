package com.petdoc.controller.rest;

import com.petdoc.dto.api.ErrorResponseDTO;
import com.petdoc.dto.api.login.LoginRequestDTO;
import com.petdoc.dto.api.login.LoginResponseDTO;
import com.petdoc.dto.api.registro.RegistroRequestDTO;
import com.petdoc.dto.api.registro.RegistroResponseDTO;
import com.petdoc.dto.web.TutorCadastroDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import com.petdoc.security.DemoRateLimiter;
import com.petdoc.service.DemoService;
import com.petdoc.service.PetService;
import com.petdoc.service.TutorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller REST para autenticacao via API.
 * Suporta o frontend Angular.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private static final String REDIRECT_DASHBOARD = "/dashboard";
    /** Header que o Angular envia ao abrir a demonstração (ver entrarComoVisitante). */
    public static final String HEADER_REQUISICAO_DO_APP = "X-Requested-With";
    public static final String VALOR_REQUISICAO_DO_APP = "XMLHttpRequest";

    private static final String REDIRECT_ONBOARDING_PRIMEIRO_PET = "/dashboard?onboarding=primeiro-pet";

    private final TutorRepository tutorRepository;
    private final PasswordEncoder passwordEncoder;
    private final PetService petService;
    private final TutorService tutorService;
    private final DemoService demoService;
    private final DemoRateLimiter demoRateLimiter;

    @Value("${server.servlet.session.timeout:30m}")
    Duration timeoutPadraoDaSessao = Duration.ofMinutes(30);

    public AuthApiController(TutorRepository tutorRepository,
                             PasswordEncoder passwordEncoder,
                             PetService petService,
                             TutorService tutorService,
                             DemoService demoService,
                             DemoRateLimiter demoRateLimiter) {
        this.tutorRepository = tutorRepository;
        this.passwordEncoder = passwordEncoder;
        this.petService = petService;
        this.tutorService = tutorService;
        this.demoService = demoService;
        this.demoRateLimiter = demoRateLimiter;
    }

    /**
     * Endpoint para login via API REST.
     * Realiza autenticacao e cria sessao Spring Security.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO loginRequest,
                                   BindingResult bindingResult,
                                   HttpServletRequest request) {

        if (bindingResult.hasErrors()) {
            List<String> erros = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());

            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Erro de valida\u00E7\u00E3o",
                    "Os dados fornecidos s\u00E3o inv\u00E1lidos",
                    request.getRequestURI(),
                    erros
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            Tutor tutor = tutorRepository.findByEmail(loginRequest.email())
                    .orElseThrow(() -> new RuntimeException("Credenciais inv\u00E1lidas"));

            if (!passwordEncoder.matches(loginRequest.senha(), tutor.getPassword())) {
                throw new RuntimeException("Credenciais inv\u00E1lidas");
            }

            iniciarSessao(tutor, request);

            LoginResponseDTO.DadosUsuarioDTO dadosUsuario =
                    LoginResponseDTO.DadosUsuarioDTO.de(tutor);

            LoginResponseDTO response = new LoginResponseDTO(
                    true,
                    "Login realizado com sucesso",
                    determinarRedirectUrl(tutor),
                    dadosUsuario
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Falha na autentica\u00E7\u00E3o",
                    "Email ou senha inv\u00E1lidos",
                    request.getRequestURI()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    /**
     * Endpoint para verificar se o usuario esta autenticado.
     */
    @GetMapping("/status")
    public ResponseEntity<?> checkAuthStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof Tutor tutorDaSessao) {

            // Relê do banco: a conta pode ter mudado de nome ou deixado de existir.
            Optional<Tutor> tutorAtual = tutorRepository.findById(tutorDaSessao.getId());
            if (tutorAtual.isEmpty()) {
                return naoAutenticado();
            }
            Tutor tutor = tutorAtual.get();

            LoginResponseDTO.DadosUsuarioDTO dadosUsuario =
                    LoginResponseDTO.DadosUsuarioDTO.de(tutor);

            LoginResponseDTO response = new LoginResponseDTO(
                    true,
                    "Usu\u00E1rio autenticado",
                    determinarRedirectUrl(tutor),
                    dadosUsuario
            );
            return ResponseEntity.ok(response);
        }

        return naoAutenticado();
    }

    private ResponseEntity<ErrorResponseDTO> naoAutenticado() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponseDTO(
                        HttpStatus.UNAUTHORIZED.value(),
                        "N\u00E3o autenticado",
                        "Usu\u00E1rio n\u00E3o est\u00E1 autenticado",
                        "/api/auth/status"
                ));
    }

    /**
     * Endpoint para registro de novo tutor via API REST.
     */
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequestDTO registroRequest,
                                      BindingResult bindingResult,
                                      HttpServletRequest request) {

        if (bindingResult.hasErrors()) {
            List<String> erros = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());

            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Erro de valida\u00E7\u00E3o",
                    String.join(", ", erros),
                    request.getRequestURI(),
                    erros
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            TutorCadastroDTO tutorDTO = new TutorCadastroDTO(
                    registroRequest.nome(),
                    registroRequest.email(),
                    registroRequest.senha()
            );

            tutorService.cadastrar(tutorDTO);

            RegistroResponseDTO response = new RegistroResponseDTO(
                    true,
                    "Cadastro realizado com sucesso! Por favor, fa\u00E7a o login.",
                    "/login"
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Erro no cadastro",
                    e.getMessage(),
                    request.getRequestURI()
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    /**
     * "Entrar como visitante": cria uma conta temporária com pets e vacinas de exemplo
     * e já inicia a sessão. A conta é apagada automaticamente depois de algumas horas.
     */
    @PostMapping("/demo")
    public ResponseEntity<?> entrarComoVisitante(
            @RequestHeader(value = HEADER_REQUISICAO_DO_APP, required = false) String requisicaoDoApp,
            HttpServletRequest request) {
        // Sem corpo JSON, um formulário de outro site conseguiria disparar este POST e trocar
        // a sessão da vítima. Exigir este header força o preflight de CORS, que bloqueia isso.
        if (!VALOR_REQUISICAO_DO_APP.equals(requisicaoDoApp)) {
            return erroDemo(HttpStatus.FORBIDDEN, "Requisi\u00E7\u00E3o inv\u00E1lida.", request);
        }

        // Quem já está numa conta demo válida continua nela, sem criar outra.
        Optional<Tutor> demoAtual = demoDaSessaoAtual();
        if (demoAtual.isPresent()) {
            return ResponseEntity.ok(respostaDemo(demoAtual.get()));
        }

        if (!demoRateLimiter.tentar(request.getRemoteAddr())) {
            return erroDemo(HttpStatus.TOO_MANY_REQUESTS,
                    "Voc\u00EA j\u00E1 abriu v\u00E1rias demonstra\u00E7\u00F5es agora. Tente de novo mais tarde ou crie sua conta.",
                    request);
        }

        try {
            Tutor tutor = demoService.criarContaDemo();
            iniciarSessao(tutor, request);

            return ResponseEntity.ok(respostaDemo(tutor));
        } catch (DemoService.DemoIndisponivelException e) {
            HttpStatus status = demoService.isHabilitada() ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.NOT_FOUND;
            return erroDemo(status, e.getMessage(), request);
        }
    }

    private Optional<Tutor> demoDaSessaoAtual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Tutor tutor && tutor.isDemo()) {
            return tutorRepository.findById(tutor.getId());
        }
        return Optional.empty();
    }

    private LoginResponseDTO respostaDemo(Tutor tutor) {
        return new LoginResponseDTO(
                true,
                "Bem-vindo \u00E0 demonstra\u00E7\u00E3o do PetDoc!",
                REDIRECT_DASHBOARD,
                LoginResponseDTO.DadosUsuarioDTO.de(tutor)
        );
    }

    private ResponseEntity<ErrorResponseDTO> erroDemo(HttpStatus status, String mensagem, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ErrorResponseDTO(
                status.value(),
                "Demonstra\u00E7\u00E3o indispon\u00EDvel",
                mensagem,
                request.getRequestURI()
        ));
    }

    /** Autentica o tutor e guarda o contexto de segurança na sessão HTTP. */
    private void iniciarSessao(Tutor tutor, HttpServletRequest request) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                tutor,
                null,
                tutor.getAuthorities()
        );

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Proteção contra fixação de sessão: quem já tinha uma sessão recebe um id novo.
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext
        );
        // A sessão demo não sobrevive à conta, que é apagada depois da validade. As demais
        // voltam ao timeout padrão (changeSessionId mantém o timeout da sessão anterior).
        Duration duracao = tutor.isDemo() ? Duration.ofHours(demoService.getValidadeHoras()) : timeoutPadraoDaSessao;
        session.setMaxInactiveInterval((int) Math.min(Integer.MAX_VALUE, duracao.toSeconds()));
    }

    private String determinarRedirectUrl(Tutor tutor) {
        return petService.contarPetsPorTutor(tutor.getId()) == 0
                ? REDIRECT_ONBOARDING_PRIMEIRO_PET
                : REDIRECT_DASHBOARD;
    }
}
