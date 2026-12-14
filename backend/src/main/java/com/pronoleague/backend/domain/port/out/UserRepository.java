package com.pronoleague.backend.domain.port.out;

import java.util.Optional;
import java.util.UUID;

import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;

/**
 * Port de sortie : ce dont le domaine a besoin pour stocker les utilisateurs.
 * Le domaine ne sait pas COMMENT c'est stocké (PostgreSQL, mémoire, autre) : c'est le rôle de l'adaptateur.
 */
public interface UserRepository {

    User save(User user);

    boolean existsByEmail(Email email);

    /** La comparaison ignore la casse : "Max" et "max" désignent le même pseudo. */
    boolean existsByPseudo(String pseudo);

    Optional<User> findByEmail(Email email);

    Optional<User> findById(UUID id);
}
