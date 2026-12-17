package com.pronoleague.backend.infrastructure.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataMembershipRepository extends JpaRepository<MembershipJpaEntity, MembershipId> {

    /** Requête JPQL (sur les entités, pas sur les tables) : on ne lit que le pseudo, jamais l'email. */
    @Query("""
            select new com.pronoleague.backend.infrastructure.persistence.MemberRow(u.pseudo, m.role, m.joinedAt)
            from MembershipJpaEntity m join UserJpaEntity u on u.id = m.id.userId
            where m.id.leagueId = :leagueId
            order by m.joinedAt
            """)
    List<MemberRow> findMembers(@Param("leagueId") UUID leagueId);
}
