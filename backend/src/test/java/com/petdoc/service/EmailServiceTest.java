package com.petdoc.service;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender javaMailSender;

    @Mock
    private TemplateEngine templateEngine;

    @Mock
    private ResourceLoader resourceLoader;

    @Mock
    private MimeMessage mimeMessage;

    @Mock
    private Resource logoResource;

    private EmailService emailService;

    @BeforeEach
    void setUp() {
        emailService = new EmailService(
                javaMailSender,
                templateEngine,
                resourceLoader,
                "noreply@petdoc.com"
        );
    }

    @Test
    void testEnviarEmailHtml_CallsTemplateEngine() {
        Context context = new Context();
        context.setVariable("nome", "João");

        when(templateEngine.process(anyString(), any(Context.class)))
                .thenReturn("<html>Email content</html>");
        when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(resourceLoader.getResource(anyString())).thenReturn(logoResource);

        emailService.enviarEmailHtml(
                "teste@email.com",
                "Assunto Teste",
                "template-teste",
                context
        );

        verify(templateEngine).process(anyString(), any(Context.class));
        verify(javaMailSender).createMimeMessage();
    }

    @Test
    void testEnviarEmailHtml_HandlesException() {
        Context context = new Context();

        when(templateEngine.process(anyString(), any(Context.class)))
                .thenThrow(new RuntimeException("Template error"));

        // Não deve lançar exceção, apenas logar o erro
        emailService.enviarEmailHtml(
                "teste@email.com",
                "Assunto Teste",
                "template-inexistente",
                context
        );

        verify(templateEngine).process(anyString(), any(Context.class));
    }
}
