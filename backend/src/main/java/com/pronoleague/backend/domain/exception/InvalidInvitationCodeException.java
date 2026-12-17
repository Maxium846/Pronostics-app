package com.pronoleague.backend.domain.exception;

public class InvalidInvitationCodeException extends RuntimeException {

    public InvalidInvitationCodeException() {
        super("Code d'invitation invalide");
    }
}
