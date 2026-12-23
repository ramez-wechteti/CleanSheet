ALTER TABLE competition
    DROP COLUMN match_updated,
    DROP COLUMN match_available;

ALTER TABLE competition_season
    ADD COLUMN match_updated TIMESTAMP WITHOUT TIME ZONE,
    ADD COLUMN match_available TIMESTAMP WITHOUT TIME ZONE;