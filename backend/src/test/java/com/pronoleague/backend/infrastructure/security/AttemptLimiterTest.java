package com.pronoleague.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class AttemptLimiterTest {

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final AttemptLimiter limiter = new AttemptLimiter(5, Duration.ofMinutes(1), horloge);

    @Test
    void autorise_5_tentatives_puis_bloque_la_sixieme() {
        for (int i = 0; i < 5; i++) {
            assertTrue(limiter.tryAcquire("ip").isEmpty(), "tentative " + (i + 1) + " autorisée");
        }
        assertTrue(limiter.tryAcquire("ip").isPresent());
    }

    @Test
    void les_cles_sont_comptees_separement() {
        for (int i = 0; i < 5; i++) {
            limiter.tryAcquire("ip-1");
        }
        assertTrue(limiter.tryAcquire("ip-1").isPresent());
        assertTrue(limiter.tryAcquire("ip-2").isEmpty());
    }

    @Test
    void indique_le_delai_avant_de_pouvoir_reessayer() {
        limiter.tryAcquire("ip");                  // à 12:00:00
        horloge.avancer(Duration.ofSeconds(20));
        for (int i = 0; i < 4; i++) {
            limiter.tryAcquire("ip");              // à 12:00:20
        }

        // La plus ancienne (12:00:00) sort de la fenêtre à 12:01:00, soit dans 40 secondes
        assertEquals(Duration.ofSeconds(40), limiter.tryAcquire("ip").orElseThrow());
    }

    @Test
    void la_fenetre_est_glissante() {
        for (int i = 0; i < 5; i++) {
            limiter.tryAcquire("ip");
        }
        horloge.avancer(Duration.ofSeconds(59));
        assertTrue(limiter.tryAcquire("ip").isPresent(), "encore bloqué après 59 s");

        horloge.avancer(Duration.ofSeconds(1));
        assertTrue(limiter.tryAcquire("ip").isEmpty(), "de nouveau autorisé après 60 s");
    }

    @Test
    void refuse_une_configuration_absurde() {
        assertThrows(IllegalArgumentException.class, () -> new AttemptLimiter(0, Duration.ofMinutes(1), horloge));
        assertThrows(IllegalArgumentException.class, () -> new AttemptLimiter(5, Duration.ZERO, horloge));
    }
}
