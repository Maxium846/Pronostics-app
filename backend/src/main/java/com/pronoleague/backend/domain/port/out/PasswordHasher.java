package com.pronoleague.backend.domain.port.out;

/**
 * Port de sortie : transformer un mot de passe en empreinte irréversible, et vérifier un mot de passe.
 * L'algorithme (BCrypt, Argon2...) est un détail technique laissé à l'adaptateur.
 */
public interface PasswordHasher {

    String hash(String motDePasseEnClair);

    /** Vrai si le mot de passe correspond à l'empreinte. On ne "déhache" jamais : on recalcule et on compare. */
    boolean matches(String motDePasseEnClair, String empreinte);
}
