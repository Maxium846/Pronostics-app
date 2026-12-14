package com.pronoleague.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.Email;
import com.pronoleague.backend.domain.model.User;

/**
 * Test de l'adaptateur JWT sans Spring : on fabrique un jeton, puis on le relit avec le décodeur.
 */
class JwtTokenIssuerTest {

    private final JwtConfig config = new JwtConfig();
    private final SecretKey cle = config.jwtSecretKey("une-cle-de-test-d-au-moins-32-caracteres");
    private final JwtTokenIssuer issuer = new JwtTokenIssuer(config.jwtEncoder(cle), Duration.ofMinutes(15));

    private final User max = new User(UUID.randomUUID(), new Email("max@test.fr"), "max", "hash", Instant.now());

    @Test
    void le_jeton_contient_l_identifiant_et_le_pseudo_mais_pas_l_email() {
        AuthToken token = issuer.issue(max);

        Jwt jwt = config.jwtDecoder(cle).decode(token.value());
        assertEquals(max.id().toString(), jwt.getSubject());
        assertEquals("max", jwt.getClaimAsString("pseudo"));
        assertNull(jwt.getClaim("email"));
    }

    @Test
    void le_jeton_expire_apres_la_duree_configuree() {
        Instant avant = Instant.now();
        AuthToken token = issuer.issue(max);

        Duration duree = Duration.between(avant, token.expiresAt());
        assertTrue(duree.compareTo(Duration.ofMinutes(14)) > 0 && duree.compareTo(Duration.ofMinutes(16)) < 0);
    }

    @Test
    void un_jeton_signe_avec_une_autre_cle_est_refuse() {
        SecretKey autreCle = config.jwtSecretKey("une-autre-cle-de-test-d-au-moins-32-caracteres");
        JwtTokenIssuer pirate = new JwtTokenIssuer(config.jwtEncoder(autreCle), Duration.ofMinutes(15));
        String jetonFalsifie = pirate.issue(max).value();

        assertThrows(JwtException.class, () -> config.jwtDecoder(cle).decode(jetonFalsifie));
    }

    @Test
    void un_jeton_expire_est_refuse() {
        // On fabrique le jeton "il y a une heure" : émis à H-60 min, expiré depuis H-45 min.
        Clock ilYaUneHeure = Clock.fixed(Instant.now().minus(Duration.ofHours(1)), ZoneOffset.UTC);
        JwtTokenIssuer issuerDansLePasse =
                new JwtTokenIssuer(config.jwtEncoder(cle), Duration.ofMinutes(15), ilYaUneHeure);
        String jeton = issuerDansLePasse.issue(max).value();

        assertThrows(JwtException.class, () -> config.jwtDecoder(cle).decode(jeton));
    }

    @Test
    void une_duree_de_validite_negative_ou_nulle_est_refusee() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtTokenIssuer(config.jwtEncoder(cle), Duration.ofMinutes(-5)));
        assertThrows(IllegalArgumentException.class,
                () -> new JwtTokenIssuer(config.jwtEncoder(cle), Duration.ZERO));
    }

    @Test
    void une_cle_trop_courte_empeche_le_demarrage() {
        assertThrows(IllegalStateException.class, () -> config.jwtSecretKey("trop-courte"));
    }
}
