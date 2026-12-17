package com.pronoleague.backend.domain.port.in;

import java.util.UUID;

import com.pronoleague.backend.domain.model.League;

/** Rejoindre une ligue avec son code d'invitation. */
public interface JoinLeagueUseCase {

    League join(UUID userId, String invitationCode);
}
