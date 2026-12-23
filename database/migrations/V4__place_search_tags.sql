CREATE TABLE place_amenities (
    place_id BIGINT NOT NULL,
    amenity_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (place_id, amenity_name),
    CONSTRAINT fk_place_amenities_place FOREIGN KEY (place_id)
        REFERENCES places(place_id) ON DELETE CASCADE
);
CREATE INDEX idx_place_amenities_name ON place_amenities(amenity_name);

CREATE TABLE place_mood_tags (
    place_id BIGINT NOT NULL,
    mood_tag VARCHAR(80) NOT NULL,
    PRIMARY KEY (place_id, mood_tag),
    CONSTRAINT fk_place_mood_tags_place FOREIGN KEY (place_id)
        REFERENCES places(place_id) ON DELETE CASCADE
);
CREATE INDEX idx_place_mood_tags_name ON place_mood_tags(mood_tag);

CREATE INDEX idx_places_rating ON places(average_rating);
