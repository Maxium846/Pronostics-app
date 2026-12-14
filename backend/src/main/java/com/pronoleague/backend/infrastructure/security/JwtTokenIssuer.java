package com.pronoleague.backend.infrastructure.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import com.pronoleague.backend.domain.model.AuthToken;
import com.pronoleague.backend.domain.model.User;
import com.pronoleague.backend.domain.port.out.TokenIssuer;

/**
 * Adaptateur : implémente le port TokenIssuer en fabriquant un JWT signé.
 * Un JWT est lisible par n'importe qui (il est seulement encodé, pas chiffré) :
 * on n'y met que l'identifiant et le pseudo, jamais l'email ni rien de secret.
 */
@Component
class JwtTokenIssuer implements TokenIssuer {

    private final JwtEncoder encoder;
    private final Duration validite;
    private final Clock horloge;

    /** Constructeur utilisé par Spring : l'heure réelle. */
    @Autowired
    JwtTokenIssuer(JwtEncoder encoder, @Value("${app.jwt.validity:15m}") Duration validite) {
        this(encoder, validite, Clock.systemUTC());
    }

    /** Constructeur pour les tests : on peut fixer "maintenant" (par exemple dans le passé). */
    JwtTokenIssuer(JwtEncoder encoder, Duration validite, Clock horloge) {
        if (validite.isNegative() || validite.isZero()) {
            throw new IllegalArgumentException("app.jwt.validity doit être une durée positive");
        }
        this.encoder = encoder;
        this.validite = validite;
        this.horloge = horloge;
    }

    @Override
    public AuthToken issue(User user) {
        Instant maintenant = horloge.instant();
        Instant expiration = maintenant.plus(validite);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.id().toString())   // "sub" : à qui appartient le jeton
                .issuedAt(maintenant)
                .expiresAt(expiration)
                .claim("pseudo", user.pseudo())
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();

        String jeton = encoder.encode(JwtEncoderParameters.from(entete, claims)).getTokenValue();
        return new AuthToken(jeton, expiration);
    }
}
