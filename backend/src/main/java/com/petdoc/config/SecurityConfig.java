package com.petdoc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http

                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .ignoringRequestMatchers("/api/**")
                        .ignoringRequestMatchers(new AntPathRequestMatcher("/logout"))
                )

                // Habilita CORS para permitir requisições do frontend Vue.js
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .authorizeHttpRequests(authorize -> authorize
                        // == Recursos Públicos (Estáticos) ==
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()

                        // == Páginas Públicas ==
                        .requestMatchers("/login", "/cadastro").permitAll()

                        // == API REST - Endpoints Públicos ==
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/version").permitAll()

                        // == API REST - Endpoints Protegidos (ROLE_USER) ==
                        .requestMatchers("/api/dashboard/**").hasRole("USER")
                        .requestMatchers("/api/racas/**").hasRole("USER")
                        .requestMatchers("/api/pets/**").hasRole("USER")
                        .requestMatchers("/api/perfil/**").hasRole("USER")

                        // == Swagger UI - Apenas ADMIN ==
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").hasRole("ADMIN")

                        // == Páginas Web (Thymeleaf) - Protegidas ==
                        .requestMatchers("/dashboard", "/pets/**", "/vacinas/**", "/perfil/**", "/ajuda").hasRole("USER")

                        // Qualquer outra requisição requer autenticação
                        .anyRequest().authenticated()
                )

                // Configuração de login via formulário (para páginas Thymeleaf)
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )

                // Tratamento de exceções - redireciona não autenticados para login
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            String requestURI = request.getRequestURI();
                            // Se for uma requisição de API, retorna 401
                            if (requestURI.startsWith("/api/")) {
                                response.sendError(401, "Não autenticado");
                            } else {
                                // Se for uma página web, redireciona para login
                                response.sendRedirect("/login");
                            }
                        })
                )

                // Configuração de logout
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }

    /**
     * Configuração de CORS para permitir requisições do frontend Vue.js
     * Permite métodos HTTP padrão e credenciais (cookies de sessão)
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
}