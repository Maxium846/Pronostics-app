package com.pronoleague.backend.infrastructure.web;

import jakarta.validation.constraints.NotNull;

/** Corps JSON reçu par POST /api/leagues. */
public record CreateLeagueRequest(@NotNull String name) {
}
