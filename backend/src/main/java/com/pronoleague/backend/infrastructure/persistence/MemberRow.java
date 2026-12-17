package com.pronoleague.backend.infrastructure.persistence;

import java.time.Instant;

import com.pronoleague.backend.domain.model.LeagueRole;

/** Ligne de résultat de la requête "membres d'une ligue" (jointure league_members + users). */
public record MemberRow(String pseudo, LeagueRole role, Instant joinedAt) {
}
