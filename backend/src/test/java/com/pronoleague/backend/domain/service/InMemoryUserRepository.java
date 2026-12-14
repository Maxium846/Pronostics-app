package com.pronoleague.backend.domain.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.out.UserRepository;

/** Faux dépôt pour les tests du domaine : une simple liste en mémoire. */
class InMemoryUserRepository implements UserRepository {

    final List<User> users = new ArrayList<>();

    @Override
    public User save(User user) {
        users.add(user);
        return user;
    }

    @Override
    public boolean existsByEmail(Email email) {
        return users.stream().anyMatch(u -> u.email().equals(email));
    }

    @Override
    public boolean existsByPseudo(String pseudo) {
        return users.stream().anyMatch(u -> u.pseudo().equalsIgnoreCase(pseudo));
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return users.stream().filter(u -> u.email().equals(email)).findFirst();
    }

    @Override
    public Optional<User> findById(UUID id) {
        return users.stream().filter(u -> u.id().equals(id)).findFirst();
    }
}
