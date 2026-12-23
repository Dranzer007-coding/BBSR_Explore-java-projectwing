-- HIDDEN GEMS: curated flag marking lesser-known places worth highlighting.
-- Defaults to FALSE; venues are flagged by the content/data owners.
ALTER TABLE places
    ADD COLUMN is_hidden_gem BOOLEAN NOT NULL DEFAULT FALSE;
