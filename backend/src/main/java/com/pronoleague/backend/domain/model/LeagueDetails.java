package com.pronoleague.backend.domain.model;

import java.util.List;

/** Une ligue et la liste de ses membres. */
public record LeagueDetails(League league, List<LeagueMember> members) {

    public LeagueDetails {
        members = List.copyOf(members); // copie non modifiable
    }
}
