package com.pronoleague.backend.domain.port.in;

/**
 * Les données nécessaires pour se connecter.
 */
public record LoginCommand(String email, String motDePasse) {

    /** On masque le mot de passe pour qu'il n'apparaisse jamais dans les logs. */
    @Override
    public String toString() {
        return "LoginCommand[email=" + email + ", motDePasse=***]";
    }
}
