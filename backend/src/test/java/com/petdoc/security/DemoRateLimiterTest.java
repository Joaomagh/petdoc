package com.petdoc.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class DemoRateLimiterTest {

    /** Relógio que o teste avança à mão. */
    private static final class RelogioManual extends Clock {
        private Instant agora = Instant.parse("2026-12-15T12:00:00Z");

        void avancar(Duration duracao) {
            agora = agora.plus(duracao);
        }

        @Override public Instant instant() { return agora; }
        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
    }

    @Test
    void bloqueiaDepoisDoLimiteELiberaQuandoAJanelaPassa() {
        RelogioManual relogio = new RelogioManual();
        DemoRateLimiter limiter = new DemoRateLimiter(relogio);
        limiter.maxPorIpPorHora = 2;

        assertThat(limiter.tentar("10.0.0.1")).isTrue();
        assertThat(limiter.tentar("10.0.0.1")).isTrue();
        assertThat(limiter.tentar("10.0.0.1")).isFalse();
        assertThat(limiter.tentar("10.0.0.2")).as("outro IP tem a própria cota").isTrue();

        relogio.avancar(Duration.ofMinutes(61));
        assertThat(limiter.tentar("10.0.0.1")).isTrue();
    }

    @Test
    void tentativaBloqueadaNaoConsomeCota() {
        RelogioManual relogio = new RelogioManual();
        DemoRateLimiter limiter = new DemoRateLimiter(relogio);
        limiter.maxPorIpPorHora = 1;

        assertThat(limiter.tentar("10.0.0.1")).isTrue();
        relogio.avancar(Duration.ofMinutes(30));
        assertThat(limiter.tentar("10.0.0.1")).isFalse();
        relogio.avancar(Duration.ofMinutes(31));
        assertThat(limiter.tentar("10.0.0.1")).as("liberado 1h depois da tentativa aceita").isTrue();
    }
}
