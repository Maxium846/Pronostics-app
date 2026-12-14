package com.pronoleague.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * Test du filtre sans Spring : de fausses requêtes HTTP (MockHttpServletRequest) et une horloge réglable.
 */
class AuthRateLimitFilterTest {

    private final HorlogeReglable horloge = new HorlogeReglable();
    private final AuthRateLimitFilter filtre =
            new AuthRateLimitFilter(new AttemptLimiter(2, Duration.ofMinutes(1), horloge));

    /** Envoie une requête au filtre ; renvoie la réponse et indique si elle a atteint le contrôleur. */
    private MockHttpServletResponse envoyer(String methode, String route, String ip, boolean[] atteint) throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest(methode, route);
        requete.setRemoteAddr(ip);
        MockHttpServletResponse reponse = new MockHttpServletResponse();
        MockFilterChain suite = new MockFilterChain();
        filtre.doFilter(requete, reponse, suite);
        atteint[0] = suite.getRequest() != null; // la suite de la chaîne a été appelée
        return reponse;
    }

    @Test
    void au_dela_de_la_limite_repond_429_avec_retry_after() throws Exception {
        boolean[] atteint = new boolean[1];
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        assertTrue(atteint[0], "les 2 premières passent");

        MockHttpServletResponse reponse = envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);

        assertEquals(429, reponse.getStatus());
        assertEquals("60", reponse.getHeader("Retry-After"));
        assertTrue(reponse.getContentAsString().contains("TOO_MANY_REQUESTS"));
        assertTrue(!atteint[0], "la requête bloquée n'atteint pas le contrôleur");
    }

    @Test
    void une_autre_ip_n_est_pas_bloquee() throws Exception {
        boolean[] atteint = new boolean[1];
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);

        MockHttpServletResponse reponse = envoyer("POST", "/api/auth/login", "5.6.7.8", atteint);

        assertEquals(200, reponse.getStatus());
        assertTrue(atteint[0]);
    }

    @Test
    void connexion_et_inscription_ont_chacune_leur_compteur() throws Exception {
        boolean[] atteint = new boolean[1];
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);

        envoyer("POST", "/api/auth/register", "1.2.3.4", atteint);

        assertTrue(atteint[0]);
    }

    @Test
    void les_autres_routes_ne_sont_pas_limitees() throws Exception {
        boolean[] atteint = new boolean[1];
        for (int i = 0; i < 10; i++) {
            MockHttpServletResponse reponse = envoyer("GET", "/api/me", "1.2.3.4", atteint);
            assertNull(reponse.getHeader("Retry-After"));
        }
        assertTrue(atteint[0]);
    }

    @Test
    void apres_la_fenetre_on_peut_reessayer() throws Exception {
        boolean[] atteint = new boolean[1];
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        envoyer("POST", "/api/auth/login", "1.2.3.4", atteint);
        assertNotNull(envoyer("POST", "/api/auth/login", "1.2.3.4", atteint).getHeader("Retry-After"));

        horloge.avancer(Duration.ofMinutes(1));

        assertEquals(200, envoyer("POST", "/api/auth/login", "1.2.3.4", atteint).getStatus());
    }
}
