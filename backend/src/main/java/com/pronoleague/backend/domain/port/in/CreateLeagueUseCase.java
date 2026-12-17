package com.pronoleague.backend.domain.port.in;

import java.util.UUID;

import com.pronoleague.backend.domain.model.League;

/** Créer une ligue privée. Le créateur en devient automatiquement l'administrateur. */
public interface CreateLeagueUseCase {

    League create(UUID userId, String name);
}
