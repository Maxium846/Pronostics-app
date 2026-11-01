package com.pronoleague.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pronoleague.backend.domain.exception.EmailAlreadyUsedException;
import com.pronoleague.backend.domain.exception.InvalidPasswordException;
import com.pronoleague.backend.domain.exception.PseudoAlreadyUsedException;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.RegisterUserCommand;
import com.pronoleague.backend.domain.port.out.PasswordHasher;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Test unitaire du cas d'usage : aucun Spring, aucune base. On remplace les ports de sortie
 * par de faux objets en mémoire.
 */
class RegisterUserServiceTest {

    /** Faux dépôt : une simple liste en mémoire. */
    static class InMemoryUserRepository implements UserRepository {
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
    }

    /** Faux hacheur : reconnaissable et prévisible. */
    static class FakePasswordHasher implements PasswordHasher {
        @Override
        public String hash(String motDePasseEnClair) {
            return "hash:" + motDePasseEnClair;
        }
    }

    private InMemoryUserRepository repository;
    private RegisterUserService service;

    @BeforeEach
    void preparer() {
        repository = new InMemoryUserRepository();
        service = new RegisterUserService(repository, new FakePasswordHasher());
    }

    @Test
    void cree_un_compte_valide() {
        User user = service.register(new RegisterUserCommand("  Max@Test.fr ", " max ", "motdepasse123"));

        assertEquals("max@test.fr", user.email().value());
        assertEquals("max", user.pseudo());
        assertEquals(1, repository.users.size());
    }

    @Test
    void ne_stocke_jamais_le_mot_de_passe_en_clair() {
        User user = service.register(new RegisterUserCommand("max@test.fr", "max", "motdepasse123"));

        assertNotEquals("motdepasse123", user.passwordHash());
        assertEquals("hash:motdepasse123", user.passwordHash());
    }

    @Test
    void refuse_un_mot_de_passe_trop_court() {
        assertThrows(InvalidPasswordException.class,
                () -> service.register(new RegisterUserCommand("max@test.fr", "max", "1234567")));
        assertTrue(repository.users.isEmpty());
    }

    @Test
    void refuse_un_mot_de_passe_absent() {
        assertThrows(InvalidPasswordException.class,
                () -> service.register(new RegisterUserCommand("max@test.fr", "max", null)));
    }

    @Test
    void refuse_un_mot_de_passe_trop_long_pour_bcrypt() {
        String tropLong = "a".repeat(73);

        assertThrows(InvalidPasswordException.class,
                () -> service.register(new RegisterUserCommand("max@test.fr", "max", tropLong)));
    }

    @Test
    void refuse_un_email_deja_utilise_meme_avec_une_casse_differente() {
        service.register(new RegisterUserCommand("max@test.fr", "max", "motdepasse123"));

        assertThrows(EmailAlreadyUsedException.class,
                () -> service.register(new RegisterUserCommand("MAX@test.fr", "autre", "motdepasse123")));
        assertEquals(1, repository.users.size());
    }

    @Test
    void refuse_un_pseudo_deja_utilise_meme_avec_une_casse_differente() {
        service.register(new RegisterUserCommand("max@test.fr", "max", "motdepasse123"));

        assertThrows(PseudoAlreadyUsedException.class,
                () -> service.register(new RegisterUserCommand("autre@test.fr", "MAX", "motdepasse123")));
        assertEquals(1, repository.users.size());
    }

    @Test
    void refuse_un_email_invalide_sans_rien_enregistrer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register(new RegisterUserCommand("pas-un-email", "max", "motdepasse123")));
        assertTrue(repository.users.isEmpty());
    }

    @Test
    void refuse_un_pseudo_invalide_sans_rien_enregistrer() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register(new RegisterUserCommand("max@test.fr", "ab", "motdepasse123")));
        assertTrue(repository.users.isEmpty());
    }
}
