package com.pronoleague.backend.domain.port.out;

/**
 * Port de sortie : transformer un mot de passe en empreinte irréversible.
 * L'algorithme (BCrypt, Argon2...) est un détail technique laissé à l'adaptateur.
 */
public interface PasswordHasher {

    String hash(String motDePasseEnClair);
}
