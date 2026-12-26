CREATE TABLE lineup_position (
    position_id BIGINT GENERATED ALWAYS AS IDENTITY not null PRIMARY KEY,
    statsbomb_id BIGINT,
    position VARCHAR not null,
    lineup_entry_id BIGINT not null,
    from_time VARCHAR,
    to_time VARCHAR,
    from_period SMALLINT,
    to_period SMALLINT,
    start_reason VARCHAR,
    end_reason VARCHAR
);

ALTER TABLE lineup_position
    ADD CONSTRAINT fk_lineup_position_lineup_entry
    FOREIGN KEY (lineup_entry_id)
    REFERENCES lineup_entry (lineup_entry_id);

ALTER TABLE lineup_entry
    DROP COLUMN position;