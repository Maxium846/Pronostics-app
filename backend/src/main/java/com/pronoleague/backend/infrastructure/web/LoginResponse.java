package com.pronoleague.backend.infrastructure.web;

import java.time.Instant;

import com.pronoleague.backend.domain.model.AuthToken;

/**
 * Réponse à une connexion réussie. "Bearer" indique au client comment renvoyer le jeton :
 * dans l'en-tête "Authorization: Bearer <accessToken>".
 */
public record LoginResponse(String accessToken, String tokenType, Instant expiresAt) {

    static LoginResponse from(AuthToken token) {
        return new LoginResponse(token.value(), "Bearer", token.expiresAt());
    }
}
