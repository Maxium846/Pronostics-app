package com.pronoleague.backend.infrastructure.web;

import jakarta.validation.constraints.NotNull;

/** Corps JSON reçu par POST /api/leagues/join. */
public record JoinLeagueRequest(@NotNull String invitationCode) {
}
