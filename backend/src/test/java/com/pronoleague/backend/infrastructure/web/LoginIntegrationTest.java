package com.pronoleague.backend.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/**
 * Test d'intégration du parcours complet : inscription, connexion, puis appel d'une route protégée
 * avec le vrai JWT renvoyé par l'API. Utilise la vraie base (Docker en local, service Postgres en CI).
 */
@SpringBootTest
@AutoConfigureMockMvc
class LoginIntegrationTest {

    private static final String MOT_DE_PASSE = "motdepasse123";

    @Autowired
    private MockMvc mockMvc;

    private String email;
    private String pseudo;

    @BeforeEach
    void inscrireUnUtilisateur() throws Exception {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        email = "login-" + suffixe + "@test.fr";
        pseudo = "l" + suffixe;
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{\"email\":\"%s\",\"pseudo\":\"%s\",\"motDePasse\":\"%s\"}",
                                email, pseudo, MOT_DE_PASSE)))
                .andExpect(status().isCreated());
    }

    private static String json(String format, Object... valeurs) {
        return String.format(format, valeurs);
    }

    private ResultActions connexion(String emailSaisi, String motDePasse) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json("{\"email\":\"%s\",\"motDePasse\":\"%s\"}", emailSaisi, motDePasse)));
    }

    private String jetonValide() throws Exception {
        String reponse = connexion(email, MOT_DE_PASSE).andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.accessToken");
    }

    @Test
    void parcours_complet_connexion_puis_route_protegee() throws Exception {
        String jeton = jetonValide();

        mockMvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.pseudo").value(pseudo));
    }

    @Test
    void la_casse_de_l_email_n_empeche_pas_la_connexion() throws Exception {
        connexion(email.toUpperCase(), MOT_DE_PASSE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void mauvais_mot_de_passe_et_email_inconnu_donnent_la_meme_reponse() throws Exception {
        connexion(email, "mauvais-mot-de-passe")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
        connexion("inconnu-" + email, MOT_DE_PASSE)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Email ou mot de passe incorrect"));
    }

    @Test
    void route_protegee_sans_jeton_renvoie_401() throws Exception {
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void jeton_modifie_renvoie_401() throws Exception {
        String jeton = jetonValide();
        // Un JWT = entête.contenu.signature. On change le premier caractère de la signature :
        // elle ne correspond plus au contenu. (Pas le dernier : ses bits de fin peuvent être ignorés.)
        int debutSignature = jeton.lastIndexOf('.') + 1;
        char c = jeton.charAt(debutSignature);
        String falsifie = jeton.substring(0, debutSignature) + (c == 'A' ? 'B' : 'A')
                + jeton.substring(debutSignature + 1);

        mockMvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + falsifie))
                .andExpect(status().isUnauthorized());
    }
}
