package com.pronoleague.backend.domain.model;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    // Longueur maximale d'une adresse email (RFC 5321) ; la colonne en base fait 255.
    static final int LONGUEUR_MAX = 254;


    public Email {

        if (value == null) {
            throw new IllegalArgumentException("Email invalide");
        }
        value = value.trim().toLowerCase(Locale.ROOT);

        if (value.length() > LONGUEUR_MAX || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Email invalide");
        }

    }

}
