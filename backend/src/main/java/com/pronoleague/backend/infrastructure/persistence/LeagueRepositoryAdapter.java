package com.pronoleague.backend.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.pronoleague.backend.domain.exception.AlreadyMemberException;
import com.pronoleague.backend.domain.model.InvitationCode;
import com.pronoleague.backend.domain.model.League;
import com.pronoleague.backend.domain.model.LeagueMember;
import com.pronoleague.backend.domain.model.Membership;
import com.pronoleague.backend.domain.port.out.LeagueRepository;

/**
 * Adaptateur : branche PostgreSQL sur le port LeagueRepository.
 */
@Component
class LeagueRepositoryAdapter implements LeagueRepository {

    private final SpringDataLeagueRepository leagues;
    private final SpringDataMembershipRepository memberships;

    LeagueRepositoryAdapter(SpringDataLeagueRepository leagues, SpringDataMembershipRepository memberships) {
        this.leagues = leagues;
        this.memberships = memberships;
    }

    /**
     * @Transactional : les deux INSERT (ligue + créateur) sont dans la même transaction.
     * Si le second échoue, le premier est annulé : jamais de ligue sans administrateur.
     * La transaction est un détail technique : elle vit ici, dans l'adaptateur, pas dans le domaine.
     */
    @Override
    @Transactional
    public void saveNewLeague(League league, Membership creator) {
        leagues.save(toEntity(league));
        memberships.save(toEntity(creator));
    }

    @Override
    public void addMember(Membership membership) {
        try {
            memberships.saveAndFlush(toEntity(membership));
        } catch (DataIntegrityViolationException doublon) {
            // Deux "rejoindre" simultanés : la clé primaire (league_id, user_id) a refusé le second
            throw new AlreadyMemberException();
        }
    }

    @Override
    public Optional<League> findById(UUID leagueId) {
        return leagues.findById(leagueId).map(this::toDomain);
    }

    @Override
    public Optional<League> findByInvitationCode(InvitationCode code) {
        return leagues.findByInvitationCode(code.value()).map(this::toDomain);
    }

    @Override
    public boolean existsByInvitationCode(InvitationCode code) {
        return leagues.existsByInvitationCode(code.value());
    }

    @Override
    public boolean isMember(UUID leagueId, UUID userId) {
        return memberships.existsById(new MembershipId(leagueId, userId));
    }

    @Override
    public List<League> findAllByMember(UUID userId) {
        return leagues.findAllByMember(userId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<LeagueMember> findMembers(UUID leagueId) {
        return memberships.findMembers(leagueId).stream()
                .map(row -> new LeagueMember(row.pseudo(), row.role(), row.joinedAt()))
                .toList();
    }

    private LeagueJpaEntity toEntity(League league) {
        return new LeagueJpaEntity(league.id(), league.name(), league.invitationCode().value(),
                league.createdBy(), league.createdAt());
    }

    private MembershipJpaEntity toEntity(Membership m) {
        return new MembershipJpaEntity(new MembershipId(m.leagueId(), m.userId()), m.role(), m.joinedAt());
    }

    private League toDomain(LeagueJpaEntity e) {
        return new League(e.getId(), e.getName(), new InvitationCode(e.getInvitationCode()),
                e.getCreatedBy(), e.getCreatedAt());
    }
}
