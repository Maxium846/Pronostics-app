package com.pronoleague.backend.domain.port.in;

/**
 * Les données nécessaires pour créer un compte.
 */
public record RegisterUserCommand(String email, String pseudo, String motDePasse) {

    /** On masque le mot de passe pour qu'il n'apparaisse jamais dans les logs. */
    @Override
    public String toString() {
        return "RegisterUserCommand[email=" + email + ", pseudo=" + pseudo + ", motDePasse=***]";
    }
}
