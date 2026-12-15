package com.petdoc.service;

import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${petdoc.lembretes.dias-antecedencia:15,7,1,0}")
    private List<Integer> diasAntecedencia = List.of(15, 7, 1, 0);

    @Value("${petdoc.app-url:http://localhost:8080}")
    private String appUrl = "http://localhost:8080";

    public LembreteService(VacinaRepository vacinaRepository, EmailService emailService) {
        this.vacinaRepository = vacinaRepository;
        this.emailService = emailService;
    }

    /**
     * Verificação agendada de reforços. Roda no horário de {@code petdoc.lembretes.cron}
     * (padrão: todo dia às 8h) e avisa com a antecedência configurada em
     * {@code petdoc.lembretes.dias-antecedencia} (padrão: 15, 7, 1 e 0 dias).
     */
    @Scheduled(cron = "${petdoc.lembretes.cron:0 0 8 * * *}")
    public void verificarLembretes() {
        log.info("Iniciando verificação de lembretes de reforço...");
        for (Integer dias : diasAntecedencia) {
            executarVerificacao(dias);
        }
        log.info("Verificação de lembretes concluída.");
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
        context.setVariable("dashboardUrl", appUrl + "/dashboard");
        // A logoUrl não será mais usada via contexto, vamos fixar o CID diretamente no html

        String assunto = String.format("Lembrete de Reforço PetDoc: %s (%s)", nomePet, nomeVacina);

        emailService.enviarEmailHtml(emailPara, assunto, "lembrete-vacina.html", context);
    }
}