package com.pronoleague.backend.infrastructure.security;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.port.out.InvitationCodeGenerator;

/**
 * Adaptateur : tire les codes d'invitation avec SecureRandom (aléatoire cryptographique).
 * java.util.Random serait prévisible : en observant quelques codes, on pourrait deviner les suivants.
 */
@Component
class SecureRandomInvitationCodeGenerator implements InvitationCodeGenerator {

    private final SecureRandom aleatoire = new SecureRandom();

    @Override
    public InvitationCode generate() {
        StringBuilder code = new StringBuilder(InvitationCode.LONGUEUR);
        for (int i = 0; i < InvitationCode.LONGUEUR; i++) {
            code.append(InvitationCode.ALPHABET.charAt(aleatoire.nextInt(InvitationCode.ALPHABET.length())));
        }
        return new InvitationCode(code.toString());
    }
}
