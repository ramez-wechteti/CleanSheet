```mermaid
erDiagram
    competition {
        BIGINT competition_id PK
        BIGINT statsbomb_id UK
        VARCHAR competition_name
        VARCHAR competition_gender
        VARCHAR country_name
        TIMESTAMPTZ match_updated
        TIMESTAMPTZ match_available
    }

    season {
        BIGINT season_id PK
        BIGINT statsbomb_id UK
        VARCHAR season_name
    }

    match {
        BIGINT match_id PK
        BIGINT statsbomb_id UK
        BIGINT competition_id FK
        BIGINT season_id FK
        VARCHAR country_name
        DATE match_date
        TIME kick_off
        BIGINT stadium_id FK
        BIGINT referee_id FK
        BIGINT home_team_id FK
        BIGINT away_team_id FK
        SMALLINT home_score
        SMALLINT away_score
        VARCHAR match_status
        INTEGER match_week
        VARCHAR competition_stage
        TIMESTAMPTZ last_updated
        JSONB metadata
        VARCHAR data_version
    }

    team {
        BIGINT team_id PK
        BIGINT statsbomb_team_id UK
        SMALLINT gender
        VARCHAR team_name
        BIGINT team_manager_id FK
        VARCHAR team_country
        BIGINT team_stadium_id FK
    }

    team_players {
        BIGINT team_id PK,FK
        BIGINT player_id PK,FK
    }

    lineup_entry {
        BIGINT lineup_entry_id PK
        BIGINT match_id FK
        BIGINT team_id FK
        BIGINT player_id FK
        INTEGER jersey_number
        VARCHAR position
        BOOLEAN is_starter
    }

    player {
        BIGINT player_id PK
        BIGINT statsbomb_player_id UK
        VARCHAR player_name
        VARCHAR player_nickname
        VARCHAR player_country
    }

    player_alias {
        BIGINT alias_id PK
        BIGINT player_id FK
        VARCHAR alias
    }

    manager {
        BIGINT manager_id PK
        VARCHAR manager_name
        VARCHAR manager_nickname
        DATE manager_dob
        VARCHAR country
    }

    stadium {
        BIGINT stadium_id PK
        VARCHAR stadium_name
        VARCHAR stadium_country
    }

    referee {
        BIGINT referee_id PK
        VARCHAR referee_name
        VARCHAR referee_country
    }

    match_events {
        BIGINT id PK
        UUID source_event_id UK
        BIGINT match_id FK
        INTEGER event_index
        TIME event_timestamp
        SMALLINT minute
        SMALLINT second
        SMALLINT period
        VARCHAR type
        JSONB type_details
        JSONB location
        SMALLINT possession
        BIGINT possession_team_id FK
        VARCHAR play_pattern
        BIGINT team_id FK
        BIGINT player_id FK
        NUMERIC duration
    }

    document {
        BIGINT document_id PK
        BIGINT match_id FK
        VARCHAR document_type
        TEXT content
        VARCHAR source_url
    }

    competition ||--o{ match : "competition_id"
    season ||--o{ match : "season_id"
    stadium ||--o{ match : "stadium_id"
    referee ||--o{ match : "referee_id"
    team ||--o{ match : "home_team_id"
    team ||--o{ match : "away_team_id"
    manager ||--o{ team : "team_manager_id"
    stadium ||--o{ team : "team_stadium_id"
    team ||--o{ team_players : "team_id"
    player ||--o{ team_players : "player_id"
    player ||--o{ player_alias : "player_id (unique w/ alias)"
    match ||--o{ lineup_entry : "match_id (unique w/ team, player)"
    team ||--o{ lineup_entry : "team_id"
    player ||--o{ lineup_entry : "player_id"
    match ||--o{ match_events : "match_id (unique w/ event_index)"
    team ||--o{ match_events : "team_id"
    team ||--o{ match_events : "possession_team_id"
    player ||--o{ match_events : "player_id"
    match ||--o{ document : "match_id"
```

