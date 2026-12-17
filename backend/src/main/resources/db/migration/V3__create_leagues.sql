-- Ligues privées et leurs membres.
CREATE TABLE leagues (
    id              UUID                     PRIMARY KEY,
    name            VARCHAR(50)              NOT NULL,
    invitation_code VARCHAR(10)              NOT NULL,
    created_by      UUID                     NOT NULL REFERENCES users (id),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_leagues_invitation_code UNIQUE (invitation_code)
);

-- Table de liaison : qui est membre de quelle ligue, avec quel rôle.
-- La clé primaire (league_id, user_id) empêche d'être deux fois membre de la même ligue.
CREATE TABLE league_members (
    league_id UUID                     NOT NULL REFERENCES leagues (id) ON DELETE CASCADE,
    user_id   UUID                     NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    role      VARCHAR(10)              NOT NULL,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (league_id, user_id),
    CONSTRAINT ck_league_members_role CHECK (role IN ('ADMIN', 'MEMBER'))
);

-- "Mes ligues" cherche par utilisateur : la clé primaire commence par league_id, il faut un index sur user_id.
CREATE INDEX idx_league_members_user ON league_members (user_id);
