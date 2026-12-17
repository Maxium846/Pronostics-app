package com.pronoleague.backend.infrastructure.web;

import java.util.UUID;

import com.pronoleague.backend.domain.model.League;

/** Une ligue vue par l'un de ses membres (qui a le droit de connaître le code pour inviter d'autres amis). */
public record LeagueResponse(UUID id, String name, String invitationCode) {

    static LeagueResponse from(League league) {
        return new LeagueResponse(league.id(), league.name(), league.invitationCode().value());
    }
}
