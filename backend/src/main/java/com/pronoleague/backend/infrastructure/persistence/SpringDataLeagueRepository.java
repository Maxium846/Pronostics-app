package com.pronoleague.backend.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataLeagueRepository extends JpaRepository<LeagueJpaEntity, UUID> {

    Optional<LeagueJpaEntity> findByInvitationCode(String invitationCode);

    boolean existsByInvitationCode(String invitationCode);

    @Query("""
            select l from LeagueJpaEntity l
            where l.id in (select m.id.leagueId from MembershipJpaEntity m where m.id.userId = :userId)
            order by l.createdAt desc
            """)
    List<LeagueJpaEntity> findAllByMember(@Param("userId") UUID userId);
}
