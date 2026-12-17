package com.pronoleague.backend.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Une ligue privée : un groupe d'amis qui s'affrontent sur leurs pronostics. */
public record League(UUID id, String name, InvitationCode invitationCode, UUID createdBy, Instant createdAt) {

    public static final int LONGUEUR_MIN_NOM = 3;
    public static final int LONGUEUR_MAX_NOM = 50;

    public League {
        Objects.requireNonNull(id, "Id obligatoire");
        Objects.requireNonNull(name, "Nom obligatoire");
        Objects.requireNonNull(invitationCode, "Code d'invitation obligatoire");
        Objects.requireNonNull(createdBy, "Créateur obligatoire");
        Objects.requireNonNull(createdAt, "Date de création obligatoire");

        name = name.trim();
        if (name.length() < LONGUEUR_MIN_NOM || name.length() > LONGUEUR_MAX_NOM) {
            throw new IllegalArgumentException(
                    "Le nom de la ligue doit faire entre " + LONGUEUR_MIN_NOM + " et " + LONGUEUR_MAX_NOM + " caractères");
        }
    }
}
