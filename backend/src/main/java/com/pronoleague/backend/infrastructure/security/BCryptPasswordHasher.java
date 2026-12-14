package com.pronoleague.backend.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.pronoleague.backend.domain.port.out.PasswordHasher;

/**
 * Adaptateur : implémente le port PasswordHasher avec l'algorithme BCrypt.
 * BCrypt est volontairement lent et ajoute un "sel" aléatoire : deux mots de passe identiques
 * donnent deux empreintes différentes.
 */
@Component
class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(String motDePasseEnClair) {
        return encoder.encode(motDePasseEnClair);
    }

    @Override
    public boolean matches(String motDePasseEnClair, String empreinte) {
        // BCrypt relit le sel stocké dans l'empreinte, rehache le mot de passe saisi et compare
        return encoder.matches(motDePasseEnClair, empreinte);
    }
}
