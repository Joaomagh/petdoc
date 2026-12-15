package com.petdoc.service;

import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class LembreteService {

    private static final Logger log = LoggerFactory.getLogger(LembreteService.class);
    private final VacinaRepository vacinaRepository;
    private final EmailService emailService;

    public LembreteService(VacinaRepository vacinaRepository, EmailService emailService) {
        this.vacinaRepository = vacinaRepository;
        this.emailService = emailService;
    }

    /**
     * PARA PRODUÇÃO:
     * roda 8:00 AM
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Profile("prod")
    public void verificarLembretesProducao() {
        log.info("[PERFIL PROD] Iniciando verificação diária de lembretes...");
        executarVerificacao(15);
        executarVerificacao(7);
        executarVerificacao(1);
        log.info("[PERFIL PROD] Verificação diária concluída.");
    }

    /**
     * PARA TESTE / DESENVOLVIMENTO:
     * Roda a cada 30 min.
     */
    @Scheduled(fixedRate = 1800000)
    @Profile("dev")
    public void verificarLembretesDesenvolvimento() {
        log.info("[PERFIL DEV] Verificando lembretes (a cada 1 minuto)...");
        executarVerificacao(0);
    }

    /**
     * Lógica central que busca vacinas para uma data alvo.
     */
    protected void executarVerificacao(int diasDeAntecedencia) {
        LocalDate dataAlvo = LocalDate.now().plusDays(diasDeAntecedencia);
        String tipoAviso = (diasDeAntecedencia == 0) ? "HOJE" : "em " + diasDeAntecedencia + " dias";

        log.info("Procurando por reforços agendados para {} (Aviso de {})", dataAlvo, tipoAviso);

        List<Vacina> vacinasParaLembrar = vacinaRepository.findByDataReforcoComPetETutor(dataAlvo);

        if (vacinasParaLembrar.isEmpty()) {
            log.info("Nenhum reforço de vacina encontrado para {}.", dataAlvo);
        } else {
            log.warn(">>> {} REFORÇO(S) ENCONTRADO(S) PARA {}:", vacinasParaLembrar.size(), dataAlvo);

            for (Vacina vacina : vacinasParaLembrar) {
                enviarLembrete(vacina, tipoAviso);
            }
        }
    }

    /**
     * Metodo responsável por processar e enviar um único lembrete.
     * A lógica de e-mail será adicionada aqui nas proximas sprints.
     */
    private void enviarLembrete(Vacina vacina, String tipoAviso) {
        String emailPara = vacina.getPet().getTutor().getEmail();
        String nomeTutor = vacina.getPet().getTutor().getNome();
        String nomePet = vacina.getPet().getNome();
        String nomeVacina = vacina.getNomeVacinaCompleto();
        String dataFormatada = vacina.getDataReforco().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        log.warn("   - LEMBRETE ({}): Vacina: {}, Pet: {}, Dono: {}",
                tipoAviso, nomeVacina, nomePet, emailPara);

        Context context = new Context();
        context.setVariable("nomeTutor", nomeTutor);
        context.setVariable("nomePet", nomePet);
        context.setVariable("nomeVacina", nomeVacina);
        context.setVariable("tipoAviso", tipoAviso.toLowerCase());
        context.setVariable("dataReforcoFormatada", dataFormatada);
        context.setVariable("dashboardUrl", "http://localhost:8080/dashboard");
        // A logoUrl não será mais usada via contexto, vamos fixar o CID diretamente no html

        String assunto = String.format("Lembrete de Reforço PetDoc: %s (%s)", nomePet, nomeVacina);

        emailService.enviarEmailHtml(emailPara, assunto, "lembrete-vacina.html", context);
    }
}