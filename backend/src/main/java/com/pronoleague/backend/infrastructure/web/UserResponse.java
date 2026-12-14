package com.pronoleague.backend.infrastructure.web;

import java.util.UUID;

import com.pronoleague.backend.domain.model.User;

/** Profil renvoyé par GET /api/me : jamais l'empreinte du mot de passe. */
public record UserResponse(UUID id, String email, String pseudo) {

    static UserResponse from(User user) {
        return new UserResponse(user.id(), user.email().value(), user.pseudo());
    }
}
