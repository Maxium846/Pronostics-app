package com.pronoleague.backend.domain.port.out;

import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.User;

/**
 * Port de sortie : fabriquer un jeton d'accès pour un utilisateur.
 * Le format (JWT, jeton opaque en base...) est un détail laissé à l'adaptateur.
 */
public interface TokenIssuer {

    AuthToken issue(User user);
}
