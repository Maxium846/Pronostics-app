package com.pronoleague.backend.domain.service;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.exception.InvalidInvitationCodeException;
import com.pronoleague.backend.domain.exception.LeagueNotFoundException;
import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueDetails;
import com.pronoleague.backend.domain.model.LeagueRole;
import com.pronoleague.backend.domain.model.Membership;
import com.pronoleague.backend.domain.port.in.CreateLeagueUseCase;
import com.pronoleague.backend.domain.port.in.GetLeagueDetailsUseCase;
import com.pronoleague.backend.domain.port.in.JoinLeagueUseCase;
import com.pronoleague.backend.domain.port.in.ListMyLeaguesUseCase;
import com.pronoleague.backend.domain.port.out.InvitationCodeGenerator;
import com.pronoleague.backend.domain.port.out.LeagueRepository;

/**
 * Cas d'usage des ligues privées. Java pur.
 * Règle de sécurité centrale (voir le modèle de menaces) : un non-membre ne voit rien d'une ligue,
 * et reçoit la même réponse que si elle n'existait pas.
 */
public class LeagueService implements CreateLeagueUseCase, JoinLeagueUseCase, ListMyLeaguesUseCase,
        GetLeagueDetailsUseCase {

    /** Une collision de codes est quasi impossible ; on réessaie quand même quelques fois par sécurité. */
    static final int ESSAIS_MAX_CODE = 5;

    private final LeagueRepository leagueRepository;
    private final InvitationCodeGenerator codeGenerator;
    private final Clock horloge;

    public LeagueService(LeagueRepository leagueRepository, InvitationCodeGenerator codeGenerator, Clock horloge) {
        this.leagueRepository = Objects.requireNonNull(leagueRepository);
        this.codeGenerator = Objects.requireNonNull(codeGenerator);
        this.horloge = Objects.requireNonNull(horloge);
    }

    @Override
    public League create(UUID userId, String name) {
        Objects.requireNonNull(userId, "Utilisateur obligatoire");
        League league = new League(UUID.randomUUID(), name, codeLibre(), userId, horloge.instant()); // valide le nom
        leagueRepository.saveNewLeague(league,
                new Membership(league.id(), userId, LeagueRole.ADMIN, league.createdAt()));
        return league;
    }

    @Override
    public League join(UUID userId, String invitationCode) {
        Objects.requireNonNull(userId, "Utilisateur obligatoire");
        League league = leagueRepository.findByInvitationCode(lireCode(invitationCode))
                .orElseThrow(InvalidInvitationCodeException::new);
        if (leagueRepository.isMember(league.id(), userId)) {
            throw new AlreadyMemberException();
        }
        leagueRepository.addMember(new Membership(league.id(), userId, LeagueRole.MEMBER, horloge.instant()));
        return league;
    }

    @Override
    public List<League> myLeagues(UUID userId) {
        Objects.requireNonNull(userId, "Utilisateur obligatoire");
        return leagueRepository.findAllByMember(userId);
    }

    @Override
    public LeagueDetails details(UUID leagueId, UUID userId) {
        Objects.requireNonNull(leagueId, "Ligue obligatoire");
        Objects.requireNonNull(userId, "Utilisateur obligatoire");
        // On vérifie l'appartenance AVANT de charger quoi que ce soit
        if (!leagueRepository.isMember(leagueId, userId)) {
            throw new LeagueNotFoundException();
        }
        League league = leagueRepository.findById(leagueId).orElseThrow(LeagueNotFoundException::new);
        return new LeagueDetails(league, leagueRepository.findMembers(leagueId));
    }

    private InvitationCode codeLibre() {
        for (int essai = 0; essai < ESSAIS_MAX_CODE; essai++) {
            InvitationCode code = codeGenerator.generate();
            if (!leagueRepository.existsByInvitationCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Impossible de trouver un code d'invitation libre");
    }

    private static InvitationCode lireCode(String saisie) {
        try {
            return new InvitationCode(saisie);
        } catch (IllegalArgumentException formatInvalide) {
            throw new InvalidInvitationCodeException();
        }
    }
}
