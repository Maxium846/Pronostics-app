package com.pronoleague.backend.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class SecureRandomInvitationCodeGeneratorTest {

    private final SecureRandomInvitationCodeGenerator generateur = new SecureRandomInvitationCodeGenerator();

    @Test
    void genere_des_codes_valides_et_tous_differents() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            // new InvitationCode(...) dans le générateur lèverait une exception si un code était invalide
            codes.add(generateur.generate().value());
        }
        assertEquals(1000, codes.size());
    }
}
