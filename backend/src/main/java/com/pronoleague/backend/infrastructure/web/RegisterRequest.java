package com.pronoleague.backend.infrastructure.web;

import jakarta.validation.constraints.NotNull;

/** Corps JSON reçu par POST /api/auth/register. */
public record RegisterRequest(
        @NotNull String email,
        @NotNull String pseudo,
        @NotNull String motDePasse) {

    /** Le mot de passe ne doit jamais apparaître dans un log. */
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + ", pseudo=" + pseudo + ", motDePasse=***]";
    }
}
