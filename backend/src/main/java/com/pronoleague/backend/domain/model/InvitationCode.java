package com.pronoleague.backend.domain.model;

import java.util.Locale;

/**
 * Code d'invitation d'une ligue privée, par exemple "K7PX2MWQ9H".
 * 10 caractères parmi 31 (sans 0/O, 1/I/L, qui se confondent à l'écrit) : environ 800 000 milliards
 * de combinaisons, impossible à deviner, surtout avec la limitation des tentatives.
 */
public record InvitationCode(String value) {

    public static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    public static final int LONGUEUR = 10;

    public InvitationCode {
        if (value == null) {
            throw new IllegalArgumentException("Code d'invitation invalide");
        }
        // L'utilisateur peut taper le code en minuscules ou avec des espaces autour
        value = value.trim().toUpperCase(Locale.ROOT);
        if (value.length() != LONGUEUR || !value.chars().allMatch(c -> ALPHABET.indexOf(c) >= 0)) {
            throw new IllegalArgumentException("Code d'invitation invalide");
        }
    }
}
