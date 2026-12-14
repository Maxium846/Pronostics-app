package com.pronoleague.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.pronoleague.backend.domain.exception.UserNotFoundException;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;

class GetCurrentUserServiceTest {

    private final InMemoryUserRepository repository = new InMemoryUserRepository();
    private final GetCurrentUserService service = new GetCurrentUserService(repository);

    @Test
    void retrouve_l_utilisateur_par_son_identifiant() {
        UUID id = UUID.randomUUID();
        repository.save(new User(id, new Email("max@test.fr"), "max", "hash", Instant.now()));

        assertEquals("max", service.getById(id).pseudo());
    }

    @Test
    void signale_un_utilisateur_introuvable() {
        assertThrows(UserNotFoundException.class, () -> service.getById(UUID.randomUUID()));
    }
}
