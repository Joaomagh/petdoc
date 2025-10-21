package com.petdoc.service;

import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LembreteService {

    private static final Logger log = LoggerFactory.getLogger(LembreteService.class);
    private final VacinaRepository vacinaRepository;

    public LembreteService(VacinaRepository vacinaRepository) {
        this.vacinaRepository = vacinaRepository;
    }

    /**
     * CENÁRIO DE PRODUÇÃO:
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Profile("prod")
    public void verificarLembretesProducao() {
        log.info("[PERFIL PROD] Iniciando verificação diária de lembretes...");
        executarVerificacao(30);
        executarVerificacao(7);
        executarVerificacao(1);
        log.info("[PERFIL PROD] Verificação diária concluída.");
    }

    /**
     * CENÁRIO DE TESTE / DESENVOLVIMENTO:
     * Roda a cada 60 segundos.
     */
    @Scheduled(fixedRate = 60000)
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

        // Por enquanto só imprimindo o lembrete no log
        log.warn("   - LEMBRETE ({}): Vacina: {}, Pet: {}, Dono: {}",
                tipoAviso,
                vacina.getNomeVacina(),
                vacina.getPet().getNome(),
                vacina.getPet().getTutor().getEmail());

        // 2. LÓGICA DE E-MAIL (PARA O FUTURO)
        /*
         *
         * try {
         * String assunto = String.format("Lembrete de Reforço (%s): %s - %s",
         * tipoAviso, vacina.getPet().getNome(), vacina.getNomeVacina());
         * * String corpoEmail = String.format(
         * "Olá %s,\n\nEste é um lembrete de que a vacina '%s' do seu pet '%s' precisa do reforço %s (%s).\n\nEquipe PetDoc",
         * vacina.getPet().getTutor().getNome(),
         * vacina.getNomeVacina(),
         * vacina.getPet().getNome(),
         * tipoAviso,
         * vacina.getDataReforco()
         * );
         * * emailService.enviarEmail(vacina.getPet().getTutor().getEmail(), assunto, corpoEmail);
         * log.info("   -> E-mail de lembrete enviado para {}", vacina.getPet().getTutor().getEmail());
         * * } catch (Exception e) {
         * log.error("   -> Falha ao enviar e-mail de lembrete para {}", vacina.getPet().getTutor().getEmail(), e);
         * }
         */
    }
}