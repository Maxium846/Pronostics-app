package com.pronoleague.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pronoleague.backend.domain.exception.InvalidCredentialsException;
import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.in.LoginCommand;
import com.pronoleague.backend.domain.port.out.TokenIssuer;

/**
 * Test unitaire du cas d'usage "se connecter" : aucun Spring, aucune base, aucun vrai JWT.
 */
class LoginServiceTest {

    /** Faux émetteur de jetons : le jeton contient le pseudo, pour vérifier à qui il a été remis. */
    static class FakeTokenIssuer implements TokenIssuer {
        @Override
        public AuthToken issue(User user) {
            return new AuthToken("jeton-de-" + user.pseudo(), Instant.now().plusSeconds(900));
        }
    }

    private InMemoryUserRepository repository;
    private FakePasswordHasher hasher;
    private LoginService service;

    @BeforeEach
    void preparer() {
        repository = new InMemoryUserRepository();
        hasher = new FakePasswordHasher();
        service = new LoginService(repository, hasher, new FakeTokenIssuer());
        repository.save(new User(UUID.randomUUID(), new Email("max@test.fr"), "max",
                "hash:motdepasse123", Instant.now()));
    }

    @Test
    void remet_un_jeton_si_les_identifiants_sont_bons() {
        AuthToken token = service.login(new LoginCommand("max@test.fr", "motdepasse123"));

        assertEquals("jeton-de-max", token.value());
    }

    @Test
    void l_email_est_normalise_avant_la_recherche() {
        AuthToken token = service.login(new LoginCommand("  MAX@Test.fr ", "motdepasse123"));

        assertEquals("jeton-de-max", token.value());
    }

    @Test
    void refuse_un_mauvais_mot_de_passe() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("max@test.fr", "mauvais-mot-de-passe")));
    }

    @Test
    void refuse_un_email_inconnu_et_hache_quand_meme_pour_ne_pas_trahir_le_compte_par_le_temps() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("inconnu@test.fr", "motdepasse123")));
        assertEquals(1, hasher.nombreDeHachages);
    }

    @Test
    void le_message_est_le_meme_pour_un_email_inconnu_et_un_mauvais_mot_de_passe() {
        String emailInconnu = assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("inconnu@test.fr", "motdepasse123"))).getMessage();
        String mauvaisMotDePasse = assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("max@test.fr", "mauvais-mot-de-passe"))).getMessage();

        assertEquals(emailInconnu, mauvaisMotDePasse);
    }

    @Test
    void refuse_un_email_mal_forme_sans_autre_erreur() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("pas-un-email", "motdepasse123")));
    }

    @Test
    void refuse_des_champs_absents() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand(null, "motdepasse123")));
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("max@test.fr", null)));
    }

    @Test
    void refuse_un_mot_de_passe_trop_long_pour_bcrypt() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginCommand("max@test.fr", "a".repeat(73))));
    }
}
