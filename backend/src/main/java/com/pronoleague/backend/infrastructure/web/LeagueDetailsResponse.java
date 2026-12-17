package com.pronoleague.backend.infrastructure.web;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.pronoleague.backend.domain.model.LeagueDetails;
import com.pronoleague.backend.domain.model.LeagueRole;

/** Détail d'une ligue : ses informations et ses membres (pseudo, rôle, date d'arrivée). */
public record LeagueDetailsResponse(UUID id, String name, String invitationCode, List<Member> members) {

    public record Member(String pseudo, LeagueRole role, Instant joinedAt) {
    }

    static LeagueDetailsResponse from(LeagueDetails details) {
        return new LeagueDetailsResponse(
                details.league().id(),
                details.league().name(),
                details.league().invitationCode().value(),
                details.members().stream().map(m -> new Member(m.pseudo(), m.role(), m.joinedAt())).toList());
    }
}
