package com.pronoleague.backend.infrastructure.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

/**
 * Outils JWT : une seule clé secrète (HMAC-SHA256) sert à SIGNER les jetons à la connexion
 * et à VÉRIFIER leur signature à chaque requête.
 */
@Configuration
public class JwtConfig {

    /** HS256 exige une clé d'au moins 256 bits, soit 32 octets. */
    static final int OCTETS_MIN_SECRET = 32;

    @Bean
    SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        byte[] octets = secret.getBytes(StandardCharsets.UTF_8);
        if (octets.length < OCTETS_MIN_SECRET) {
            // Mieux vaut refuser de démarrer qu'émettre des jetons faciles à falsifier
            throw new IllegalStateException(
                    "app.jwt.secret doit faire au moins " + OCTETS_MIN_SECRET + " octets");
        }
        return new SecretKeySpec(octets, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        // Vérifie la signature et la date d'expiration de chaque jeton reçu
        return NimbusJwtDecoder.withSecretKey(jwtSecretKey).macAlgorithm(MacAlgorithm.HS256).build();
    }
}
