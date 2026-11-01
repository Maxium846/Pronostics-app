-- Table des utilisateurs.
-- "users" et non "user" : USER est un mot réservé en SQL.
CREATE TABLE users (
    id            UUID                     PRIMARY KEY,
    email         VARCHAR(255)             NOT NULL,
    pseudo        VARCHAR(20)              NOT NULL,
    password_hash VARCHAR(100)             NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_users_email UNIQUE (email)
);

-- Pseudo unique sans tenir compte de la casse : "Max" et "max" sont le même pseudo.
-- C'est la vraie protection contre deux inscriptions simultanées.
CREATE UNIQUE INDEX uq_users_pseudo_lower ON users (LOWER(pseudo));
