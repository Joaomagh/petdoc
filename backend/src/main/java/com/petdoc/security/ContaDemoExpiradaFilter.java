package com.petdoc.security;

import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Encerra a sessão de uma conta de demonstração que já foi apagada pela limpeza automática.
 *
 * <p>O usuário autenticado fica guardado na sessão, que pode durar mais que a conta demo.
 * Sem este filtro, a sessão continuaria "logada" apontando para um tutor inexistente e as
 * telas quebrariam. Aqui a sessão é invalidada e a requisição segue como anônima: a API
 * responde 401 e o Angular leva o visitante de volta ao login.</p>
 *
 * <p>Só consulta o banco para contas demo, então não pesa nas contas comuns.</p>
 */
public class ContaDemoExpiradaFilter extends OncePerRequestFilter {

    private final TutorRepository tutorRepository;

    public ContaDemoExpiradaFilter(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.getPrincipal() instanceof Tutor tutor
                && tutor.isDemo()
                && !tutorRepository.existsById(tutor.getId())) {
            SecurityContextHolder.clearContext();
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }

        chain.doFilter(request, response);
    }
}
