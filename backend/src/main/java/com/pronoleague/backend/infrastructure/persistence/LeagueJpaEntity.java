package com.pronoleague.backend.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Une ligue dans la base (table "leagues"). */
@Entity
@Table(name = "leagues")
public class LeagueJpaEntity {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "invitation_code", nullable = false, length = 10)
    private String invitationCode;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected LeagueJpaEntity() {
        // exigé par JPA
    }

    public LeagueJpaEntity(UUID id, String name, String invitationCode, UUID createdBy, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.invitationCode = invitationCode;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getInvitationCode() { return invitationCode; }
    public UUID getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
}
