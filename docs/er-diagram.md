# BBSR-explore Entity Relationship Diagram

## Overview

This ER diagram represents the relational database structure of **BBSR-explore**.

It contains 11 core entities required for user management, place discovery, reviews, recommendations, and itinerary planning.

## ER Diagram

```mermaid
erDiagram

    ROLES ||--o{ USERS : has

    USERS ||--o{ REVIEWS : writes
    PLACES ||--o{ REVIEWS : receives

    USERS ||--o{ FAVORITES : saves
    PLACES ||--o{ FAVORITES : added_to

    CATEGORIES ||--o{ PLACES : classifies

    PLACES ||--o{ PLACE_IMAGES : contains

    USERS ||--o{ USER_PREFERENCES : has
    CATEGORIES ||--o{ USER_PREFERENCES : preferred_by

    USERS ||--o{ RECOMMENDATION_INTERACTIONS : performs
    PLACES ||--o{ RECOMMENDATION_INTERACTIONS : receives

    USERS ||--o{ ITINERARIES : creates

    ITINERARIES ||--o{ ITINERARY_STOPS : contains
    PLACES ||--o{ ITINERARY_STOPS : included_in

    ROLES {
        INT role_id PK
        VARCHAR role_name
        VARCHAR description
    }

    USERS {
        BIGINT user_id PK
        INT role_id FK
        VARCHAR username
        VARCHAR email
        VARCHAR password_hash
        VARCHAR full_name
    }

    CATEGORIES {
        INT category_id PK
        VARCHAR category_name
        VARCHAR description
    }

    PLACES {
        BIGINT place_id PK
        INT category_id FK
        VARCHAR place_name
        TEXT address
        DECIMAL latitude
        DECIMAL longitude
        DECIMAL min_price
        DECIMAL max_price
        JSON opening_hours
        BOOLEAN is_wheelchair_accessible
        BOOLEAN has_parking
        BOOLEAN has_restroom
        DECIMAL average_rating
        BOOLEAN is_active
        BOOLEAN is_hidden_gem
    }

    PLACE_IMAGES {
        BIGINT image_id PK
        BIGINT place_id FK
        VARCHAR image_url
        VARCHAR caption
        BOOLEAN is_primary
    }

    REVIEWS {
        BIGINT review_id PK
        BIGINT user_id FK
        BIGINT place_id FK
        TINYINT rating
        TEXT review_text
    }

    FAVORITES {
        BIGINT favorite_id PK
        BIGINT user_id FK
        BIGINT place_id FK
    }

    USER_PREFERENCES {
        BIGINT preference_id PK
        BIGINT user_id FK
        INT category_id FK
        DECIMAL preference_score
    }

    RECOMMENDATION_INTERACTIONS {
        BIGINT interaction_id PK
        BIGINT user_id FK
        BIGINT place_id FK
        VARCHAR interaction_type
        VARCHAR recommendation_source
    }

    ITINERARIES {
        BIGINT itinerary_id PK
        BIGINT user_id FK
        VARCHAR itinerary_name
        DATE travel_date
        DECIMAL budget_min
        DECIMAL budget_max
    }

    ITINERARY_STOPS {
        BIGINT stop_id PK
        BIGINT itinerary_id FK
        BIGINT place_id FK
        INT stop_order
        TIME planned_arrival_time
        TIME planned_departure_time
    }
```

## Relationship Explanation

| Relationship | Description |
|---|---|
| Roles – Users | One role can be assigned to multiple users. |
| Users – Reviews | A user can write multiple reviews. |
| Places – Reviews | A place can receive multiple reviews. |
| Users – Favorites | A user can save multiple places. |
| Places – Favorites | A place can be favourited by multiple users. |
| Categories – Places | One category can contain multiple places. |
| Places – Place Images | A place can have multiple images. |
| Users – User Preferences | A user can have multiple preferences. |
| Categories – User Preferences | A category can be preferred by multiple users. |
| Users – Recommendation Interactions | A user can perform multiple interactions. |
| Places – Recommendation Interactions | A place can receive multiple interactions. |
| Users – Itineraries | A user can create multiple itineraries. |
| Itineraries – Itinerary Stops | An itinerary can contain multiple stops. |
| Places – Itinerary Stops | A place can appear in multiple itinerary stops. |

## Conclusion

The ER diagram represents all 11 core entities and their relationships, providing the foundation for the BBSR-explore relational MySQL database (`database/schema.sql`).
