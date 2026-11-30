CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE event
(
    id       BIGINT NOT NULL,
    name     VARCHAR(255),
    location geometry(Point, 4326),
    CONSTRAINT pk_event PRIMARY KEY (id)
);

CREATE INDEX idx_event_location ON event USING GIST (location);
