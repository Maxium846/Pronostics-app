package com.pronoleague.backend.domain.exception;

public class AlreadyMemberException extends RuntimeException {

    public AlreadyMemberException() {
        super("Tu fais déjà partie de cette ligue");
    }
}
