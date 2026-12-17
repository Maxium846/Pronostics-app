package com.pronoleague.backend.domain.port.in;

import java.util.List;
import java.util.UUID;

import com.pronoleague.backend.domain.model.League;

/** Les ligues dont l'utilisateur est membre. */
public interface ListMyLeaguesUseCase {

    List<League> myLeagues(UUID userId);
}
