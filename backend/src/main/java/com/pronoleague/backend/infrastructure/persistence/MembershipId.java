package com.pronoleague.backend.infrastructure.persistence;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Clé composée de la table league_members : (league_id, user_id). */
@Embeddable
public class MembershipId implements Serializable {

    @Column(name = "league_id")
    private UUID leagueId;

    @Column(name = "user_id")
    private UUID userId;

    protected MembershipId() {
        // exigé par JPA
    }

    public MembershipId(UUID leagueId, UUID userId) {
        this.leagueId = leagueId;
        this.userId = userId;
    }

    public UUID getLeagueId() { return leagueId; }
    public UUID getUserId() { return userId; }

    // Une clé composée DOIT redéfinir equals et hashCode : JPA compare les clés par valeur
    @Override
    public boolean equals(Object autre) {
        return autre instanceof MembershipId id
                && Objects.equals(leagueId, id.leagueId) && Objects.equals(userId, id.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(leagueId, userId);
    }
}
