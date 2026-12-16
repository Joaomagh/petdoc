package com.petdoc.controller.rest;

import com.petdoc.dto.api.ErrorResponseDTO;
import com.petdoc.dto.api.login.LoginRequestDTO;
import com.petdoc.dto.api.login.LoginResponseDTO;
import com.petdoc.dto.api.registro.RegistroRequestDTO;
import com.petdoc.dto.api.registro.RegistroResponseDTO;
import com.petdoc.dto.web.TutorCadastroDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import com.petdoc.service.DemoService;
import com.petdoc.service.PetService;
import com.petdoc.service.TutorService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para autenticacao via API.
 * Suporta o frontend Angular.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private static final String REDIRECT_DASHBOARD = "/dashboard";
    private static final String REDIRECT_ONBOARDING_PRIMEIRO_PET = "/dashboard?onboarding=primeiro-pet";

    private final TutorRepository tutorRepository;
    private final PasswordEncoder passwordEncoder;
    private final PetService petService;
    private final TutorService tutorService;
    private final DemoService demoService;

    public AuthApiController(TutorRepository tutorRepository,
                             PasswordEncoder passwordEncoder,
                             PetService petService,
                             TutorService tutorService,
                             DemoService demoService) {
        this.tutorRepository = tutorRepository;
        this.passwordEncoder = passwordEncoder;
        this.petService = petService;
        this.tutorService = tutorService;
        this.demoService = demoService;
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
                && authentication.getPrincipal() instanceof Tutor tutor) {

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
    public ResponseEntity<?> entrarComoVisitante(HttpServletRequest request) {
        try {
            Tutor tutor = demoService.criarContaDemo();
            iniciarSessao(tutor, request);

            return ResponseEntity.ok(new LoginResponseDTO(
                    true,
                    "Bem-vindo \u00E0 demonstra\u00E7\u00E3o do PetDoc!",
                    REDIRECT_DASHBOARD,
                    LoginResponseDTO.DadosUsuarioDTO.de(tutor)
            ));
        } catch (DemoService.DemoIndisponivelException e) {
            HttpStatus status = demoService.isHabilitada() ? HttpStatus.SERVICE_UNAVAILABLE : HttpStatus.NOT_FOUND;
            return ResponseEntity.status(status).body(new ErrorResponseDTO(
                    status.value(),
                    "Demonstra\u00E7\u00E3o indispon\u00EDvel",
                    e.getMessage(),
                    request.getRequestURI()
            ));
        }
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

        HttpSession session = request.getSession(true);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                securityContext
        );
    }

    private String determinarRedirectUrl(Tutor tutor) {
        return petService.contarPetsPorTutor(tutor.getId()) == 0
                ? REDIRECT_ONBOARDING_PRIMEIRO_PET
                : REDIRECT_DASHBOARD;
    }
}
