package com.pronoleague.backend.domain.exception;

public class PseudoAlreadyUsedException extends RuntimeException {

    public PseudoAlreadyUsedException() {
        super("Ce pseudo est déjà utilisé");
    }
}
