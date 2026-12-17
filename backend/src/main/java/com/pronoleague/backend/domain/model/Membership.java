package com.pronoleague.backend.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** L'appartenance d'un utilisateur à une ligue. */
public record Membership(UUID leagueId, UUID userId, LeagueRole role, Instant joinedAt) {

    public Membership {
        Objects.requireNonNull(leagueId, "Ligue obligatoire");
        Objects.requireNonNull(userId, "Utilisateur obligatoire");
        Objects.requireNonNull(role, "Rôle obligatoire");
        Objects.requireNonNull(joinedAt, "Date d'arrivée obligatoire");
    }
}
