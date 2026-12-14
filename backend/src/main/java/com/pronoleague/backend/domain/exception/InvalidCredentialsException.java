package com.pronoleague.backend.domain.exception;

/**
 * Connexion refusée. Le message est volontairement le même que l'email soit inconnu
 * ou que le mot de passe soit faux : on ne révèle pas quels comptes existent.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email ou mot de passe incorrect");
    }
}
