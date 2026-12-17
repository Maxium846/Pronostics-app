package com.pronoleague.backend.infrastructure.persistence;

import java.time.Instant;

import org.springframework.data.domain.Persistable;

import com.pronoleague.backend.domain.model.LeagueRole;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Une appartenance dans la base (table "league_members").
 *
 * Persistable : par défaut, Spring Data voit un identifiant déjà rempli et croit l'entité existante.
 * Il ferait alors une MISE À JOUR au lieu d'une insertion : un membre qui "rejoint" une seconde fois
 * écraserait silencieusement sa ligne (un ADMIN deviendrait MEMBER). Avec isNew() à vrai,
 * Spring Data fait une vraie insertion, et la clé primaire refuse le doublon.
 */
@Entity
@Table(name = "league_members")
public class MembershipJpaEntity implements Persistable<MembershipId> {

    @EmbeddedId
    private MembershipId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 10)
    private LeagueRole role;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    @Transient
    private boolean nouveau = true;

    protected MembershipJpaEntity() {
        // exigé par JPA
    }

    public MembershipJpaEntity(MembershipId id, LeagueRole role, Instant joinedAt) {
        this.id = id;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    @Override
    public MembershipId getId() { return id; }

    @Override
    public boolean isNew() { return nouveau; }

    @PostLoad
    @PostPersist
    void marquerCommeExistante() { nouveau = false; }

    public LeagueRole getRole() { return role; }
    public Instant getJoinedAt() { return joinedAt; }
}
