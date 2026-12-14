package com.pronoleague.backend.infrastructure.web;

import jakarta.validation.constraints.NotNull;

/** Corps JSON reçu par POST /api/auth/login. */
public record LoginRequest(@NotNull String email, @NotNull String motDePasse) {

    /** Le mot de passe ne doit jamais apparaître dans un log. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", motDePasse=***]";
    }
}
