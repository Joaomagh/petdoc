package com.petdoc.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;
    private final ResourceLoader resourceLoader;
    private final String remetente;

    public EmailService(JavaMailSender javaMailSender,
                        TemplateEngine templateEngine,
                        ResourceLoader resourceLoader,
                        @Value("${petdoc.mail.sender}") String remetente) {
        this.javaMailSender = javaMailSender;
        this.templateEngine = templateEngine;
        this.resourceLoader = resourceLoader;
        this.remetente = remetente;
    }

    public void enviarEmailHtml(String para, String assunto, String nomeTemplate, Context context) {
        try {

            String corpoHtml = templateEngine.process("email/" + nomeTemplate, context);
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(remetente);
            helper.setTo(para);
            helper.setSubject(assunto);
            helper.setText(corpoHtml, true);

            final Resource logoResource = resourceLoader.getResource("classpath:static/images/petdoc-logo_compressed2.png");
            helper.addInline("petdoc-logo_compressed2.png", logoResource, "image/png");

            javaMailSender.send(mimeMessage);
            log.info("E-mail HTML enviado com sucesso para {}", para);

        } catch (MessagingException e) {
            log.error("Erro ao enviar e-mail HTML para {}: {}", para, e.getMessage());
        } catch (Exception e) {
            log.error("Erro inesperado ao processar template de e-mail para {}: {}", para, e.getMessage());
        }
    }
}