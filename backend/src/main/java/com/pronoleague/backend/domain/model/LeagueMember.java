package com.pronoleague.backend.domain.model;

import java.time.Instant;

/** Un membre tel qu'on l'affiche dans une ligue : son pseudo, pas son email ni son identifiant. */
public record LeagueMember(String pseudo, LeagueRole role, Instant joinedAt) {
}
