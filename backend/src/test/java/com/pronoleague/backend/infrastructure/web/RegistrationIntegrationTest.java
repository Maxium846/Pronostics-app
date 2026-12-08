package com.pronoleague.backend.infrastructure.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.port.out.UserRepository;

/**
 * Test d'intégration : toute la chaîne (web, sécurité, domaine, JPA, vraie base PostgreSQL).
 * Il utilise la base de développement (Docker en local, service Postgres en CI).
 * Chaque test utilise des valeurs aléatoires pour ne jamais dépendre des données existantes.
 */
@SpringBootTest
@AutoConfigureMockMvc
class RegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    private ResultActions inscrire(String email, String pseudo, String motDePasse) throws Exception {
        String corps = String.format(
                "{\"email\":\"%s\",\"pseudo\":\"%s\",\"motDePasse\":\"%s\"}", email, pseudo, motDePasse);
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(corps));
    }

    private static String suffixeUnique() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    void une_inscription_est_enregistree_en_base() throws Exception {
        String suffixe = suffixeUnique();
        String email = "user-" + suffixe + "@test.fr";

        inscrire(email, "u" + suffixe, "motdepasse123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(email));

        assertTrue(userRepository.existsByEmail(new Email(email)));
    }

    @Test
    void un_deuxieme_compte_avec_le_meme_email_est_refuse() throws Exception {
        String suffixe = suffixeUnique();
        String email = "dup-" + suffixe + "@test.fr";

        inscrire(email, "a" + suffixe, "motdepasse123").andExpect(status().isCreated());
        inscrire(email.toUpperCase(), "b" + suffixe, "motdepasse123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void un_pseudo_deja_pris_est_refuse_meme_avec_une_autre_casse() throws Exception {
        String suffixe = suffixeUnique();
        String pseudo = "p" + suffixe;

        inscrire("p1-" + suffixe + "@test.fr", pseudo, "motdepasse123").andExpect(status().isCreated());
        inscrire("p2-" + suffixe + "@test.fr", pseudo.toUpperCase(), "motdepasse123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PSEUDO_ALREADY_USED"));
    }

    @Test
    void un_email_trop_long_est_refuse_en_400_et_non_comme_un_doublon() throws Exception {
        String suffixe = suffixeUnique();
        String emailTropLong = "a".repeat(250) + "@test.fr";

        inscrire(emailTropLong, "l" + suffixe, "motdepasse123")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void un_mot_de_passe_trop_court_est_refuse() throws Exception {
        String suffixe = suffixeUnique();

        inscrire("court-" + suffixe + "@test.fr", "c" + suffixe, "1234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PASSWORD"));
    }
}
