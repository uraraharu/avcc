-- Schéma initial de l'API Aux Claviers Citoyens.
-- Les entités dépendantes d'un tournoi (équipes, rounds, matchs, scores) sont supprimées en cascade :
-- elles n'existent pas en dehors du tournoi.

CREATE TABLE utilisateurs (
    id                UUID PRIMARY KEY,
    email             VARCHAR(254) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(100) NOT NULL,
    nom               VARCHAR(100)
);

CREATE TABLE jeux (
    id        UUID PRIMARY KEY,
    titre     VARCHAR(100) NOT NULL,
    image_url VARCHAR(2048)
);

-- Évènements propres à un jeu rapportant des points de classement (victoire, pentakill...)
CREATE TABLE evenements (
    id      UUID PRIMARY KEY,
    jeu_id  UUID         NOT NULL REFERENCES jeux (id) ON DELETE CASCADE,
    libelle VARCHAR(100) NOT NULL,
    points  INTEGER      NOT NULL
);
CREATE INDEX idx_evenements_jeu ON evenements (jeu_id);

CREATE TABLE joueurs (
    id         UUID PRIMARY KEY,
    tagname    VARCHAR(50) NOT NULL UNIQUE,
    avatar_url VARCHAR(2048)
);

CREATE TABLE tournois (
    id             UUID PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    actif          BOOLEAN      NOT NULL DEFAULT TRUE,
    date_debut     DATE,
    date_fin       DATE,
    jeu_id         UUID         NOT NULL REFERENCES jeux (id) ON DELETE RESTRICT,
    nombre_equipes INTEGER      NOT NULL CHECK (nombre_equipes >= 2),
    CONSTRAINT chk_tournois_dates CHECK (date_fin IS NULL OR date_debut IS NULL OR date_fin >= date_debut)
);
CREATE INDEX idx_tournois_jeu ON tournois (jeu_id);

CREATE TABLE equipes (
    id         UUID PRIMARY KEY,
    tournoi_id UUID         NOT NULL REFERENCES tournois (id) ON DELETE CASCADE,
    nom        VARCHAR(100) NOT NULL,
    image_url  VARCHAR(2048),
    -- Points de classement remportés lors du tournoi (distincts des scores de match)
    points     INTEGER      NOT NULL DEFAULT 0,
    CONSTRAINT uq_equipes_tournoi_nom UNIQUE (tournoi_id, nom)
);

CREATE TABLE equipe_joueurs (
    equipe_id UUID NOT NULL REFERENCES equipes (id) ON DELETE CASCADE,
    joueur_id UUID NOT NULL REFERENCES joueurs (id) ON DELETE CASCADE,
    PRIMARY KEY (equipe_id, joueur_id)
);
CREATE INDEX idx_equipe_joueurs_joueur ON equipe_joueurs (joueur_id);

CREATE TABLE rounds (
    id         UUID PRIMARY KEY,
    tournoi_id UUID    NOT NULL REFERENCES tournois (id) ON DELETE CASCADE,
    numero     INTEGER NOT NULL CHECK (numero >= 1),
    CONSTRAINT uq_rounds_tournoi_numero UNIQUE (tournoi_id, numero)
);

CREATE TABLE matchs (
    id       UUID PRIMARY KEY,
    round_id UUID    NOT NULL REFERENCES rounds (id) ON DELETE CASCADE,
    numero   INTEGER NOT NULL CHECK (numero >= 1),
    CONSTRAINT uq_matchs_round_numero UNIQUE (round_id, numero)
);

-- Score de chaque équipe participant à un match
CREATE TABLE scores (
    match_id  UUID    NOT NULL REFERENCES matchs (id) ON DELETE CASCADE,
    equipe_id UUID    NOT NULL REFERENCES equipes (id) ON DELETE CASCADE,
    score     INTEGER NOT NULL DEFAULT 0 CHECK (score >= 0),
    PRIMARY KEY (match_id, equipe_id)
);
CREATE INDEX idx_scores_equipe ON scores (equipe_id);
