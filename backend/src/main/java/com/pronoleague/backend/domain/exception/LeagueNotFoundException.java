package com.pronoleague.backend.domain.exception;

/**
 * Ligue inexistante OU ligue dont l'utilisateur n'est pas membre : même réponse dans les deux cas,
 * pour ne pas révéler l'existence d'une ligue privée à un non-membre.
 */
public class LeagueNotFoundException extends RuntimeException {

    public LeagueNotFoundException() {
        super("Ligue introuvable");
    }
}
