package com.pronoleague.backend.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class InvitationCodeTest {

    @Test
    void accepte_un_code_valide() {
        assertEquals("K7PX2MWQ9H", new InvitationCode("K7PX2MWQ9H").value());
    }

    @Test
    void normalise_les_minuscules_et_les_espaces() {
        assertEquals("K7PX2MWQ9H", new InvitationCode("  k7px2mwq9h ").value());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "",             // vide
            "K7PX2MWQ9",    // 9 caractères
            "K7PX2MWQ9HA",  // 11 caractères
            "K7PX2MWQ0H",   // 0 : exclu (confusion avec O)
            "K7PX2MWQOH",   // O : exclu
            "K7PX2MWQ1H",   // 1 : exclu (confusion avec I et L)
            "K7PX-MWQ9H",   // caractère spécial
            "K7PX MWQ9H"    // espace au milieu
    })
    void refuse_un_code_invalide(String valeur) {
        assertThrows(IllegalArgumentException.class, () -> new InvitationCode(valeur));
    }
}
