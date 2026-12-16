package com.petdoc.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Limita quantas contas de demonstração um mesmo IP cria por hora.
 *
 * <p>Sem isso, um script anônimo poderia lotar o limite global de contas demo e deixar
 * a demonstração indisponível para todo mundo. Fica em memória: basta para uma única
 * instância do app e zera quando ele reinicia.</p>
 */
@Component
public class DemoRateLimiter {

    private static final Duration JANELA = Duration.ofHours(1);
    private static final Duration INTERVALO_DE_LIMPEZA = Duration.ofMinutes(1);
    private static final int MAX_IPS_EM_MEMORIA = 10_000;

    private final Map<String, Deque<Instant>> criacoesPorIp = new ConcurrentHashMap<>();
    private final Clock clock;
    private volatile Instant ultimaLimpeza = Instant.EPOCH;

    @Value("${petdoc.demo.max-por-ip-hora:5}")
    int maxPorIpPorHora = 5;

    public DemoRateLimiter() {
        this(Clock.systemUTC());
    }

    DemoRateLimiter(Clock clock) {
        this.clock = clock;
    }

    /** Registra uma tentativa do IP e diz se ela está dentro do limite. */
    public boolean tentar(String ip) {
        Instant agora = clock.instant();
        Instant inicioDaJanela = agora.minus(JANELA);
        boolean[] permitido = {false};

        criacoesPorIp.compute(ip, (chave, tentativas) -> {
            Deque<Instant> fila = tentativas == null ? new ArrayDeque<>() : tentativas;
            while (!fila.isEmpty() && fila.peekFirst().isBefore(inicioDaJanela)) {
                fila.pollFirst();
            }
            if (fila.size() < maxPorIpPorHora) {
                fila.addLast(agora);
                permitido[0] = true;
            }
            return fila;
        });

        if (criacoesPorIp.size() > MAX_IPS_EM_MEMORIA
                && agora.isAfter(ultimaLimpeza.plus(INTERVALO_DE_LIMPEZA))) {
            ultimaLimpeza = agora;
            descartarIpsSemTentativasRecentes(inicioDaJanela);
            // Muitos IPs ativos ao mesmo tempo (ex.: rodízio de endereços): zera o mapa em vez
            // de deixá-lo crescer sem limite. O limite global de contas demo continua valendo.
            if (criacoesPorIp.size() > MAX_IPS_EM_MEMORIA) {
                criacoesPorIp.clear();
            }
        }
        return permitido[0];
    }

    private void descartarIpsSemTentativasRecentes(Instant inicioDaJanela) {
        for (String ip : criacoesPorIp.keySet()) {
            criacoesPorIp.computeIfPresent(ip, (chave, fila) -> {
                while (!fila.isEmpty() && fila.peekFirst().isBefore(inicioDaJanela)) {
                    fila.pollFirst();
                }
                return fila.isEmpty() ? null : fila;
            });
        }
    }
}
