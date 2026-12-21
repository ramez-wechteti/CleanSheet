CREATE TABLE  competition (
    competition_id bigint GENERATED ALWAYS AS IDENTITY not null primary key,
    statsbomb_id bigint unique not null,
    competition_name varchar not null,
    competition_gender varchar,
    country_name varchar,
    match_updated timestamptz,
    match_available timestamptz
);

CREATE TABLE season (
                        season_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                        statsbomb_id BIGINT UNIQUE,
                        season_name VARCHAR
);

CREATE TABLE competition_season (
                       competition_id BIGINT NOT NULL,
                       season_id BIGINT NOT NULL,
                       CONSTRAINT pk_competition_season PRIMARY KEY (competition_id, season_id),
                       CONSTRAINT fk_competition_season_competition
                       FOREIGN KEY (competition_id) REFERENCES competition (competition_id),
                       CONSTRAINT fk_competition_season_season
                       FOREIGN KEY (season_id) REFERENCES season (season_id)
);

CREATE TABLE match (
                       match_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                       statsbomb_id BIGINT UNIQUE,
                       competition_id BIGINT NOT NULL,
                       season_id BIGINT NOT NULL,
                       country_name VARCHAR,
                       match_date DATE,
                       kick_off TIME,
                       home_team_id BIGINT NOT NULL,
                       away_team_id BIGINT NOT NULL,
                       home_score SMALLINT,
                       away_score SMALLINT,
                       match_status VARCHAR,
                       match_week INTEGER,
                       competition_stage VARCHAR,
                       last_updated TIMESTAMPTZ,
                       metadata JSONB,
                       data_version VARCHAR
);

CREATE TABLE team (
                      team_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                      statsbomb_team_id BIGINT UNIQUE,
                      gender VARCHAR,
                      team_name VARCHAR,
                      team_country VARCHAR
);

CREATE TABLE player (
                        player_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                        statsbomb_player_id BIGINT UNIQUE,
                        player_name VARCHAR,
                        player_nickname VARCHAR,
                        player_country VARCHAR
);

CREATE TABLE player_alias (
                              alias_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                              player_id BIGINT NOT NULL,
                              alias VARCHAR NOT NULL,
                              CONSTRAINT uq_player_alias_player_alias UNIQUE (player_id, alias)
);

CREATE TABLE lineup_entry (
                              lineup_entry_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                              match_id BIGINT NOT NULL,
                              team_id BIGINT NOT NULL,
                              player_id BIGINT NOT NULL,
                              jersey_number INTEGER,
                              position VARCHAR,
                              is_starter BOOLEAN,
                              CONSTRAINT uq_lineup_entry_match_team_player UNIQUE (match_id, team_id, player_id)
);

CREATE TABLE match_events (
                              id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                              source_event_id UUID UNIQUE NOT NULL,
                              match_id BIGINT NOT NULL,
                              event_index INTEGER NOT NULL,
                              event_timestamp TIME,
                              minute SMALLINT,
                              second SMALLINT,
                              period SMALLINT,
                              type VARCHAR,
                              type_details JSONB,
                              location JSONB,
                              possession SMALLINT,
                              possession_team_id BIGINT,
                              play_pattern VARCHAR,
                              team_id BIGINT,
                              player_id BIGINT,
                              duration NUMERIC,
                              CONSTRAINT uq_match_events_match_event_index UNIQUE (match_id, event_index)
);

CREATE TABLE document (
                          document_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
                          match_id BIGINT NOT NULL,
                          document_type VARCHAR NOT NULL,
                          content TEXT NOT NULL,
                          source_url VARCHAR
);

ALTER TABLE match
    ADD CONSTRAINT fk_match_competition_season
        FOREIGN KEY (competition_id, season_id)
        REFERENCES competition_season (competition_id, season_id),
    ADD CONSTRAINT fk_match_home_team
        FOREIGN KEY (home_team_id) REFERENCES team (team_id),
    ADD CONSTRAINT fk_match_away_team
        FOREIGN KEY (away_team_id) REFERENCES team (team_id)
    ;

ALTER TABLE player_alias
    ADD CONSTRAINT fk_player_alias_player
        FOREIGN KEY (player_id) REFERENCES player (player_id);

ALTER TABLE lineup_entry
    ADD CONSTRAINT fk_lineup_entry_match
        FOREIGN KEY (match_id) REFERENCES match (match_id),
    ADD CONSTRAINT fk_lineup_entry_team
        FOREIGN KEY (team_id) REFERENCES team (team_id),
    ADD CONSTRAINT fk_lineup_entry_player
        FOREIGN KEY (player_id) REFERENCES player (player_id);

ALTER TABLE match_events
    ADD CONSTRAINT fk_match_events_match
        FOREIGN KEY (match_id) REFERENCES match (match_id),
    ADD CONSTRAINT fk_match_events_possession_team
        FOREIGN KEY (possession_team_id) REFERENCES team (team_id),
    ADD CONSTRAINT fk_match_events_team
        FOREIGN KEY (team_id) REFERENCES team (team_id),
    ADD CONSTRAINT fk_match_events_player
        FOREIGN KEY (player_id) REFERENCES player (player_id);

ALTER TABLE document
    ADD CONSTRAINT fk_document_match
        FOREIGN KEY (match_id) REFERENCES match (match_id);

-- match
CREATE INDEX idx_match_competition_id ON match (competition_id);
CREATE INDEX idx_match_season_id ON match (season_id);
CREATE INDEX idx_match_home_team_id ON match (home_team_id);
CREATE INDEX idx_match_away_team_id ON match (away_team_id);
CREATE INDEX idx_match_date ON match (match_date);

-- lineup_entry (match_id already leads uq_lineup_entry_match_team_player)
CREATE INDEX idx_lineup_entry_team_id ON lineup_entry (team_id);
CREATE INDEX idx_lineup_entry_player_id ON lineup_entry (player_id);

-- match_events (match_id already leads uq_match_events_match_event_index)
CREATE INDEX idx_match_events_team_id ON match_events (team_id) WHERE team_id IS NOT NULL;
CREATE INDEX idx_match_events_player_id ON match_events (player_id) WHERE player_id IS NOT NULL;
CREATE INDEX idx_match_events_possession_team_id ON match_events (possession_team_id) WHERE possession_team_id IS NOT NULL;
CREATE INDEX idx_match_events_match_type ON match_events (match_id, type);

-- document
CREATE INDEX idx_document_match_id ON document (match_id);
CREATE INDEX idx_document_type ON document (document_type);