package com.pronoleague.backend.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Jeton d'accès remis à un utilisateur connecté, et sa date d'expiration.
 * Le domaine ne sait pas que c'est un JWT : c'est un détail de l'adaptateur.
 */
public record AuthToken(String value, Instant expiresAt) {

    public AuthToken {
        Objects.requireNonNull(value, "Valeur du jeton obligatoire");
        Objects.requireNonNull(expiresAt, "Date d'expiration obligatoire");
    }

    /** Le jeton donne accès au compte : il ne doit pas apparaître dans les logs. */
    @Override
    public String toString() {
        return "AuthToken[value=***, expiresAt=" + expiresAt + "]";
    }
}
