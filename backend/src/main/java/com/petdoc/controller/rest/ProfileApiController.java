package com.petdoc.controller.rest;

import com.petdoc.dto.api.ErrorResponseDTO;
import com.petdoc.dto.api.profile.ProfileDataDTO;
import com.petdoc.dto.api.profile.ProfileInfoDTO;
import com.petdoc.dto.api.profile.ProfilePasswordDTO;
import com.petdoc.dto.api.profile.ProfileResponseDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import com.petdoc.security.UsuarioLogadoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller REST para gerenciamento de perfil do usuário
 * Suporta o frontend Angular
 */
@RestController
@RequestMapping("/api/perfil")
public class ProfileApiController {

    private final UsuarioLogadoService usuarioLogadoService;
    private final TutorRepository tutorRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfileApiController(UsuarioLogadoService usuarioLogadoService,
                                TutorRepository tutorRepository,
                                PasswordEncoder passwordEncoder) {
        this.usuarioLogadoService = usuarioLogadoService;
        this.tutorRepository = tutorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Endpoint GET /api/perfil
     * Busca e retorna os dados (nome, e-mail) do usuário logado
     */
    @GetMapping
    public ResponseEntity<?> getPerfil() {
        try {
            Tutor tutor = usuarioLogadoService.getTutorAutenticado();
            ProfileInfoDTO profileInfo = ProfileInfoDTO.fromTutor(tutor);

            return ResponseEntity.ok(ProfileResponseDTO.sucesso(
                    "Dados do perfil carregados com sucesso",
                    profileInfo
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ProfileResponseDTO.erro("Usuário não autenticado"));
        }
    }

    /**
     * Endpoint PUT /api/perfil/dados
     * Recebe um DTO para atualizar o nome e/ou e-mail
     */
    @PutMapping("/dados")
    public ResponseEntity<?> atualizarDados(
            @Valid @RequestBody ProfileDataDTO dto,
            BindingResult bindingResult,
            HttpServletRequest request) {

        // Valida erros de binding
        if (bindingResult.hasErrors()) {
            List<String> erros = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());

            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Erro de validação",
                    String.join(", ", erros),
                    request.getRequestURI(),
                    erros
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            Tutor tutor = usuarioLogadoService.getTutorAutenticado();
            if (tutor.isDemo()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ProfileResponseDTO.erro("Contas de demonstra\u00E7\u00E3o n\u00E3o podem alterar dados. Crie sua conta para personalizar o perfil."));
            }

            // Verifica se o e-mail já está em uso por outro usuário
            if (!tutor.getEmail().equals(dto.email())) {
                if (tutorRepository.findByEmail(dto.email()).isPresent()) {
                    return ResponseEntity.badRequest()
                            .body(ProfileResponseDTO.erro("E-mail já está em uso por outro usuário"));
                }
            }

            // Atualiza os dados
            tutor.setNome(dto.nome());
            tutor.setEmail(dto.email());
            tutorRepository.save(tutor);
            atualizarUsuarioDaSessao(tutor, request);

            ProfileInfoDTO profileInfo = ProfileInfoDTO.fromTutor(tutor);
            return ResponseEntity.ok(ProfileResponseDTO.sucesso(
                    "Dados atualizados com sucesso!",
                    profileInfo
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ProfileResponseDTO.erro("Erro ao atualizar dados: " + e.getMessage()));
        }
    }

    /**
     * Endpoint PUT /api/perfil/senha
     * Recebe um DTO com a senha antiga e a nova senha, valida a senha antiga
     * e, se estiver correta, atualiza para a nova
     */
    @PutMapping("/senha")
    public ResponseEntity<?> alterarSenha(
            @Valid @RequestBody ProfilePasswordDTO dto,
            BindingResult bindingResult,
            HttpServletRequest request) {

        // Valida erros de binding
        if (bindingResult.hasErrors()) {
            List<String> erros = bindingResult.getAllErrors()
                    .stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());

            ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                    HttpStatus.BAD_REQUEST.value(),
                    "Erro de validação",
                    String.join(", ", erros),
                    request.getRequestURI(),
                    erros
            );
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            Tutor tutor = usuarioLogadoService.getTutorAutenticado();
            if (tutor.isDemo()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ProfileResponseDTO.erro("Contas de demonstra\u00E7\u00E3o n\u00E3o podem alterar dados. Crie sua conta para personalizar o perfil."));
            }

            // Verifica se a senha atual está correta
            if (!passwordEncoder.matches(dto.senhaAtual(), tutor.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ProfileResponseDTO.erro("Senha atual incorreta"));
            }

            // Atualiza a senha
            String novaSenhaCriptografada = passwordEncoder.encode(dto.novaSenha());
            tutor.setSenha(novaSenhaCriptografada);
            tutorRepository.save(tutor);

            return ResponseEntity.ok(ProfileResponseDTO.sucesso(
                    "Senha alterada com sucesso!",
                    null
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ProfileResponseDTO.erro("Erro ao alterar senha: " + e.getMessage()));
        }
    }

    /**
     * Mantém a sessão coerente após trocar o e-mail: o usuário logado é identificado pelo
     * e-mail (authentication.getName()), então a autenticação guardada precisa ser renovada.
     */
    private void atualizarUsuarioDaSessao(Tutor tutor, HttpServletRequest request) {
        Authentication novaAutenticacao =
                new UsernamePasswordAuthenticationToken(tutor, null, tutor.getAuthorities());
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(novaAutenticacao);
        SecurityContextHolder.setContext(contexto);

        HttpSession sessao = request.getSession(false);
        if (sessao != null) {
            sessao.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, contexto);
        }
    }
}
