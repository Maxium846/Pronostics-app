package com.pronoleague.backend.domain.port.in;

import com.pronoleague.backend.domain.model.AuthToken;

/**
 * Port d'entrée : vérifier des identifiants et remettre un jeton d'accès.
 */
public interface LoginUseCase {

    AuthToken login(LoginCommand command);
}
