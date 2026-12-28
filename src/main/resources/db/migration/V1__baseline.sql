-- Minimal baseline: proves that migrations run. Domain tables come in later versions.
CREATE TABLE schema_info (
    id          integer PRIMARY KEY,
    description text NOT NULL
);

INSERT INTO schema_info (id, description) VALUES (1, 'KartingRating baseline');
