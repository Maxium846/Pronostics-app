package com.pronoleague.backend.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueMember;
import com.pronoleague.backend.domain.model.Membership;

/** Port de sortie : stockage des ligues et de leurs membres. */
public interface LeagueRepository {

    /**
     * Enregistre une nouvelle ligue ET son premier membre (le créateur), en une seule opération :
     * soit les deux sont enregistrés, soit aucun (pas de ligue sans administrateur).
     */
    void saveNewLeague(League league, Membership creator);

    /** Ajoute un membre. Lève AlreadyMemberException s'il fait déjà partie de la ligue. */
    void addMember(Membership membership);

    Optional<League> findById(UUID leagueId);

    Optional<League> findByInvitationCode(InvitationCode code);

    boolean existsByInvitationCode(InvitationCode code);

    boolean isMember(UUID leagueId, UUID userId);

    /** Les ligues dont l'utilisateur est membre, les plus récentes d'abord. */
    List<League> findAllByMember(UUID userId);

    /** Les membres d'une ligue, par ordre d'arrivée. */
    List<LeagueMember> findMembers(UUID leagueId);
}
