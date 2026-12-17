package com.pronoleague.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LeagueTest {

    private static League avecLeNom(String nom) {
        return new League(UUID.randomUUID(), nom, new InvitationCode("K7PX2MWQ9H"), UUID.randomUUID(), Instant.now());
    }

    @Test
    void retire_les_espaces_autour_du_nom() {
        assertEquals("Les potes", avecLeNom("  Les potes ").name());
    }

    @Test
    void accepte_les_longueurs_limites() {
        avecLeNom("a".repeat(3));
        avecLeNom("a".repeat(50));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "ab", "  ab  "})
    void refuse_un_nom_trop_court(String nom) {
        assertThrows(IllegalArgumentException.class, () -> avecLeNom(nom));
    }

    @Test
    void refuse_un_nom_trop_long() {
        assertThrows(IllegalArgumentException.class, () -> avecLeNom("a".repeat(51)));
    }

    @Test
    void refuse_un_nom_absent() {
        assertThrows(NullPointerException.class, () -> avecLeNom(null));
    }
}
