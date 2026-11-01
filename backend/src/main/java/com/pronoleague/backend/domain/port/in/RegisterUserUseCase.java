package com.pronoleague.backend.domain.port.in;

import com.pronoleague.backend.domain.model.User;

/**
 * Port d'entrée : ce que l'application sait faire. Le contrôleur web appellera cette interface.
 */
public interface RegisterUserUseCase {

    User register(RegisterUserCommand command);
}
