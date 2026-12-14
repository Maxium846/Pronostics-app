package com.pronoleague.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher hasher = new BCryptPasswordHasher();

    @Test
    void l_empreinte_n_est_pas_le_mot_de_passe_et_le_verifie() {
        String empreinte = hasher.hash("motdepasse123");

        assertNotEquals("motdepasse123", empreinte);
        assertTrue(empreinte.startsWith("$2"), "format BCrypt attendu");
        BCryptPasswordEncoder verification = new BCryptPasswordEncoder();
        assertTrue(verification.matches("motdepasse123", empreinte));
        assertFalse(verification.matches("autre-mot-de-passe", empreinte));
    }

    @Test
    void matches_reconnait_le_bon_mot_de_passe_et_refuse_les_autres() {
        String empreinte = hasher.hash("motdepasse123");

        assertTrue(hasher.matches("motdepasse123", empreinte));
        assertFalse(hasher.matches("motdepasse124", empreinte));
    }

    @Test
    void deux_hachages_du_meme_mot_de_passe_sont_differents() {
        assertNotEquals(hasher.hash("motdepasse123"), hasher.hash("motdepasse123"));
    }
}
