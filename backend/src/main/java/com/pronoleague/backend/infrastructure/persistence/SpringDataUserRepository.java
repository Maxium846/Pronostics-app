package com.pronoleague.backend.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface Spring Data : Spring génère lui-même l'implémentation à partir du nom des méthodes.
 */
interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, UUID> {

    boolean existsByEmail(String email);

    boolean existsByPseudoIgnoreCase(String pseudo);

    Optional<UserJpaEntity> findByEmail(String email);
}
