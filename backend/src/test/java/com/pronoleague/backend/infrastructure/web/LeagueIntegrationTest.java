package com.pronoleague.backend.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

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
 * Parcours complet des ligues avec la vraie base et de vrais jetons :
 * Alice crée une ligue, Bob la rejoint avec le code, Charlie (non membre) ne voit rien.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LeagueIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    /** Inscrit un utilisateur au nom unique, le connecte et renvoie son jeton. */
    private String nouvelUtilisateurConnecte(String prefixe) throws Exception {
        String suffixe = UUID.randomUUID().toString().substring(0, 8);
        String email = prefixe + "-" + suffixe + "@test.fr";
        String identifiants = String.format(
                "{\"email\":\"%s\",\"pseudo\":\"%s\",\"motDePasse\":\"motdepasse123\"}", email, prefixe + suffixe);
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(identifiants))
                .andExpect(status().isCreated());
        String reponse = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(identifiants))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(reponse, "$.accessToken");
    }

    private ResultActions requete(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder builder,
                                  String jeton) throws Exception {
        return mockMvc.perform(builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton));
    }

    @Test
    void parcours_complet_creer_rejoindre_consulter() throws Exception {
        String alice = nouvelUtilisateurConnecte("alice");
        String bob = nouvelUtilisateurConnecte("bob");
        String charlie = nouvelUtilisateurConnecte("charlie");

        // Alice crée la ligue
        String creation = requete(post("/api/leagues").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Les potes du foot\"}"), alice)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String idLigue = JsonPath.read(creation, "$.id");
        String code = JsonPath.read(creation, "$.invitationCode");

        // Bob la rejoint avec le code, tapé en minuscules
        requete(post("/api/leagues/join").contentType(MediaType.APPLICATION_JSON)
                .content("{\"invitationCode\":\"" + code.toLowerCase() + "\"}"), bob)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idLigue));

        // Bob voit la ligue dans "mes ligues" et son détail avec les 2 membres
        requete(get("/api/leagues"), bob)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(idLigue));
        requete(get("/api/leagues/" + idLigue), bob)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.members.length()").value(2))
                .andExpect(jsonPath("$.members[0].role").value("ADMIN"))
                .andExpect(jsonPath("$.members[1].role").value("MEMBER"));

        // Bob ne peut pas rejoindre deux fois
        requete(post("/api/leagues/join").contentType(MediaType.APPLICATION_JSON)
                .content("{\"invitationCode\":\"" + code + "\"}"), bob)
                .andExpect(status().isConflict());

        // Charlie, non membre, ne voit rien : même réponse qu'une ligue qui n'existe pas
        requete(get("/api/leagues/" + idLigue), charlie)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LEAGUE_NOT_FOUND"));
        requete(get("/api/leagues/" + UUID.randomUUID()), charlie)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("LEAGUE_NOT_FOUND"));
        requete(get("/api/leagues"), charlie)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void un_code_inexistant_est_refuse() throws Exception {
        String dan = nouvelUtilisateurConnecte("dan");

        requete(post("/api/leagues/join").contentType(MediaType.APPLICATION_JSON)
                .content("{\"invitationCode\":\"ZZZZZZZZZZ\"}"), dan)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("INVALID_INVITATION_CODE"));
    }

    @Test
    void sans_jeton_rien_n_est_accessible() throws Exception {
        mockMvc.perform(get("/api/leagues")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/leagues").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\"}"))
                .andExpect(status().isUnauthorized());
    }
}
