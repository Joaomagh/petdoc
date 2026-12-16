package com.petdoc.config;

import com.petdoc.repository.TutorRepository;
import com.petdoc.security.ContaDemoExpiradaFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http, TutorRepository tutorRepository) throws Exception {
        http
                // A API é consumida pelo SPA Angular servido na mesma origem (cookie de sessão SameSite=Lax)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .ignoringRequestMatchers("/api/**")
                        .ignoringRequestMatchers(new AntPathRequestMatcher("/logout"))
                )

                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .authorizeHttpRequests(authorize -> authorize
                        // == API REST - Endpoints Públicos ==
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/version").permitAll()
                        .requestMatchers("/actuator/health").permitAll()

                        // == API REST - Endpoints Protegidos (ROLE_USER) ==
                        .requestMatchers("/api/dashboard/**").hasRole("USER")
                        .requestMatchers("/api/racas/**").hasRole("USER")
                        .requestMatchers("/api/pets/**").hasRole("USER")
                        .requestMatchers("/api/perfil/**").hasRole("USER")
                        .requestMatchers("/api/**").authenticated()

                        // == Swagger UI - Apenas ADMIN ==
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").hasRole("ADMIN")

                        // == Frontend Angular (arquivos estáticos + rotas do SPA) ==
                        // A proteção das telas é feita pelos guards do Angular; os dados vêm da API protegida acima.
                        .anyRequest().permitAll()
                )

                // Não autenticado: API responde 401 (o Angular redireciona para /login)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )

                // Sessão de conta demo já apagada vira anônima (API responde 401)
                .addFilterAfter(new ContaDemoExpiradaFilter(tutorRepository), SecurityContextHolderFilter.class)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT))
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    /**
     * Configuração de CORS para permitir requisições do frontend Angular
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