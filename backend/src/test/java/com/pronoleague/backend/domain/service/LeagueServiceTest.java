package com.pronoleague.backend.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.exception.InvalidInvitationCodeException;
import com.pronoleague.backend.domain.exception.LeagueNotFoundException;
import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueDetails;
import com.pronoleague.backend.domain.model.LeagueRole;
import com.pronoleague.backend.domain.model.Membership;
import com.pronoleague.backend.domain.port.out.InvitationCodeGenerator;

class LeagueServiceTest {

    /** Faux générateur : renvoie les codes qu'on lui a préparés, dans l'ordre. */
    static class FakeInvitationCodeGenerator implements InvitationCodeGenerator {
        final Deque<String> codes = new ArrayDeque<>();

        @Override
        public InvitationCode generate() {
            return new InvitationCode(codes.removeFirst());
        }
    }

    private static final Instant MAINTENANT = Instant.parse("2026-12-17T12:00:00Z");
    private final UUID alice = UUID.randomUUID();
    private final UUID bob = UUID.randomUUID();
    private final UUID charlie = UUID.randomUUID();

    private InMemoryLeagueRepository repository;
    private FakeInvitationCodeGenerator codes;
    private LeagueService service;

    @BeforeEach
    void preparer() {
        repository = new InMemoryLeagueRepository();
        codes = new FakeInvitationCodeGenerator();
        codes.codes.addAll(List.of("AAAAAAAAAA", "BBBBBBBBBB", "CCCCCCCCCC"));
        service = new LeagueService(repository, codes, Clock.fixed(MAINTENANT, ZoneOffset.UTC));
    }

    @Test
    void le_createur_devient_administrateur_de_sa_ligue() {
        League league = service.create(alice, "  Les potes ");

        assertEquals("Les potes", league.name());
        assertEquals("AAAAAAAAAA", league.invitationCode().value());
        assertEquals(List.of(new Membership(league.id(), alice, LeagueRole.ADMIN, MAINTENANT)), repository.memberships);
    }

    @Test
    void un_code_deja_pris_est_remplace_par_un_autre() {
        service.create(alice, "Première");                       // prend AAAAAAAAAA
        codes.codes.addFirst("AAAAAAAAAA");                        // le générateur retombe sur le même

        League deuxieme = service.create(bob, "Deuxième");

        assertEquals("BBBBBBBBBB", deuxieme.invitationCode().value());
    }

    @Test
    void un_nom_invalide_ne_cree_rien() {
        assertThrows(IllegalArgumentException.class, () -> service.create(alice, "ab"));
        assertTrue(repository.leagues.isEmpty());
    }

    @Test
    void on_rejoint_une_ligue_avec_son_code_meme_tape_en_minuscules() {
        League league = service.create(alice, "Les potes");

        League rejointe = service.join(bob, " aaaaaaaaaa ");

        assertEquals(league.id(), rejointe.id());
        assertTrue(repository.isMember(league.id(), bob));
        assertEquals(LeagueRole.MEMBER, repository.memberships.get(1).role());
    }

    @Test
    void un_code_inconnu_ou_mal_forme_est_refuse() {
        service.create(alice, "Les potes");

        assertThrows(InvalidInvitationCodeException.class, () -> service.join(bob, "ZZZZZZZZZZ"));
        assertThrows(InvalidInvitationCodeException.class, () -> service.join(bob, "n'importe quoi"));
        assertThrows(InvalidInvitationCodeException.class, () -> service.join(bob, null));
    }

    @Test
    void on_ne_rejoint_pas_deux_fois_la_meme_ligue() {
        service.create(alice, "Les potes");
        service.join(bob, "AAAAAAAAAA");

        assertThrows(AlreadyMemberException.class, () -> service.join(bob, "AAAAAAAAAA"));
        assertThrows(AlreadyMemberException.class, () -> service.join(alice, "AAAAAAAAAA"));
    }

    @Test
    void mes_ligues_ne_contient_que_celles_dont_je_suis_membre() {
        League ligueAlice = service.create(alice, "Ligue d'Alice");
        service.create(bob, "Ligue de Bob");

        assertEquals(List.of(ligueAlice), service.myLeagues(alice));
        assertEquals(List.of(), service.myLeagues(charlie));
    }

    @Test
    void un_membre_voit_le_detail_et_les_membres() {
        League league = service.create(alice, "Les potes");
        service.join(bob, "AAAAAAAAAA");

        LeagueDetails details = service.details(league.id(), bob);

        assertEquals("Les potes", details.league().name());
        assertEquals(2, details.members().size());
        assertEquals(LeagueRole.ADMIN, details.members().get(0).role());
    }

    @Test
    void un_non_membre_recoit_la_meme_reponse_qu_une_ligue_inexistante() {
        League league = service.create(alice, "Les potes");

        assertThrows(LeagueNotFoundException.class, () -> service.details(league.id(), charlie));
        assertThrows(LeagueNotFoundException.class, () -> service.details(UUID.randomUUID(), alice));
    }
}
