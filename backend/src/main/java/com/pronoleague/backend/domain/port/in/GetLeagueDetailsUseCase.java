package com.pronoleague.backend.domain.port.in;

import java.util.UUID;

import com.pronoleague.backend.domain.model.LeagueDetails;

/** Le détail d'une ligue (dont ses membres), réservé à ses membres. */
public interface GetLeagueDetailsUseCase {

    LeagueDetails details(UUID leagueId, UUID userId);
}
