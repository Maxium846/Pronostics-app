package com.pronoleague.backend.domain.service;

import java.util.Objects;
import java.util.UUID;

import com.pronoleague.backend.domain.exception.UserNotFoundException;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.GetCurrentUserUseCase;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Cas d'usage "qui suis-je ?". On relit l'utilisateur en base plutôt que de se fier au contenu du jeton :
 * on obtient ainsi des données à jour, et un compte supprimé n'est plus reconnu.
 */
public class GetCurrentUserService implements GetCurrentUserUseCase {

    private final UserRepository userRepository;

    public GetCurrentUserService(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    @Override
    public User getById(UUID id) {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        return userRepository.findById(id).orElseThrow(UserNotFoundException::new);
    }
}
