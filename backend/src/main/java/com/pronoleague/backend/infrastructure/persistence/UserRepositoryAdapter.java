package com.pronoleague.backend.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.pronoleague.backend.domain.exception.EmailAlreadyUsedException;
import com.pronoleague.backend.domain.exception.PseudoAlreadyUsedException;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Adaptateur : branche PostgreSQL (via Spring Data) sur le port UserRepository du domaine.
 * Il convertit entre le record User (domaine) et l'entité JPA (base).
 */
@Component
class UserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository jpaRepository;

    UserRepositoryAdapter(SpringDataUserRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        try {
            UserJpaEntity saved = jpaRepository.saveAndFlush(toEntity(user));
            return toDomain(saved);
        } catch (DataIntegrityViolationException e) {
            // Deux inscriptions simultanées : la contrainte d'unicité de la base a tranché.
            if (jpaRepository.existsByEmail(user.email().value())) {
                throw new EmailAlreadyUsedException();
            }
            if (jpaRepository.existsByPseudoIgnoreCase(user.pseudo())) {
                throw new PseudoAlreadyUsedException();
            }
            // Autre violation (valeur trop longue, colonne manquante...) : ce n'est pas un doublon,
            // on ne la déguise pas en erreur métier.
            throw e;
        }
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }

    @Override
    public boolean existsByPseudo(String pseudo) {
        return jpaRepository.existsByPseudoIgnoreCase(pseudo);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value()).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    private UserJpaEntity toEntity(User user) {
        return new UserJpaEntity(user.id(), user.email().value(), user.pseudo(),
                user.passwordHash(), user.createdAt());
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(entity.getId(), new Email(entity.getEmail()), entity.getPseudo(),
                entity.getPasswordHash(), entity.getCreatedAt());
    }
}
