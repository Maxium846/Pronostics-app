package com.pronoleague.backend.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Horloge de test qu'on peut avancer à la main, pour simuler le passage du temps sans attendre. */
class HorlogeReglable extends Clock {

    private Instant maintenant = Instant.parse("2026-01-01T12:00:00Z");

    void avancer(Duration duree) {
        maintenant = maintenant.plus(duree);
    }

    @Override
    public Instant instant() {
        return maintenant;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }
}
