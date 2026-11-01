package com.pronoleague.backend.infrastructure.web;

import java.util.UUID;

import com.pronoleague.backend.domain.model.User;

/** Réponse renvoyée au navigateur : jamais le mot de passe ni son empreinte. */
public record RegisterResponse(UUID id, String email, String pseudo) {

    static RegisterResponse from(User user) {
        return new RegisterResponse(user.id(), user.email().value(), user.pseudo());
    }
}
