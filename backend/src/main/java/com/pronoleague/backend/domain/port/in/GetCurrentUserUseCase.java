package com.pronoleague.backend.domain.port.in;

import java.util.UUID;

import com.pronoleague.backend.domain.model.User;

/**
 * Port d'entrée : retrouver l'utilisateur connecté à partir de son identifiant (lu dans le jeton).
 */
public interface GetCurrentUserUseCase {

    User getById(UUID id);
}
