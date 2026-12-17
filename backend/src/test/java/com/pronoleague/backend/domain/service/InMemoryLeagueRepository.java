package com.pronoleague.backend.domain.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueMember;
import com.pronoleague.backend.domain.model.Membership;
import com.pronoleague.backend.domain.port.out.LeagueRepository;

/** Faux dépôt de ligues en mémoire. Le "pseudo" d'un membre est ici l'identifiant de l'utilisateur. */
class InMemoryLeagueRepository implements LeagueRepository {

    final List<League> leagues = new ArrayList<>();
    final List<Membership> memberships = new ArrayList<>();

    @Override
    public void saveNewLeague(League league, Membership creator) {
        leagues.add(league);
        memberships.add(creator);
    }

    @Override
    public void addMember(Membership membership) {
        if (isMember(membership.leagueId(), membership.userId())) {
            throw new AlreadyMemberException();
        }
        memberships.add(membership);
    }

    @Override
    public Optional<League> findById(UUID leagueId) {
        return leagues.stream().filter(l -> l.id().equals(leagueId)).findFirst();
    }

    @Override
    public Optional<League> findByInvitationCode(InvitationCode code) {
        return leagues.stream().filter(l -> l.invitationCode().equals(code)).findFirst();
    }

    @Override
    public boolean existsByInvitationCode(InvitationCode code) {
        return findByInvitationCode(code).isPresent();
    }

    @Override
    public boolean isMember(UUID leagueId, UUID userId) {
        return memberships.stream().anyMatch(m -> m.leagueId().equals(leagueId) && m.userId().equals(userId));
    }

    @Override
    public List<League> findAllByMember(UUID userId) {
        return leagues.stream()
                .filter(l -> isMember(l.id(), userId))
                .sorted(Comparator.comparing(League::createdAt).reversed())
                .toList();
    }

    @Override
    public List<LeagueMember> findMembers(UUID leagueId) {
        return memberships.stream()
                .filter(m -> m.leagueId().equals(leagueId))
                .map(m -> new LeagueMember(m.userId().toString(), m.role(), m.joinedAt()))
                .toList();
    }
}
