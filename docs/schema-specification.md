# BBSR-explore Database Schema Specification

## 1. Introduction

This document describes the relational MySQL database schema designed for **BBSR-explore** (`database/schema.sql`).

The database supports user management, place discovery, categories, reviews, favourites, recommendations, and multi-stop itinerary planning across 11 core tables.

## 2. Database Information

| Property | Value |
|---|---|
| Database Name | `bbsr_explore` |
| Database Type | MySQL |
| Number of Tables | 11 |
| Data Model | Relational |
| Primary Keys | Auto-increment IDs |
| Relationships | Foreign Keys |

## 3. Table Specifications

### 3.1 `roles`

Stores access-control roles.

| Column | Data Type | Constraint |
|---|---|---|
| `role_id` | `INT` | Primary Key, Auto Increment |
| `role_name` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` |
| `description` | `VARCHAR(255)` | Optional |

### 3.2 `users`

Stores registered user information.

| Column | Data Type | Constraint |
|---|---|---|
| `user_id` | `BIGINT` | Primary Key, Auto Increment |
| `role_id` | `INT` | Foreign Key, `NOT NULL` |
| `username` | `VARCHAR(100)` | `NOT NULL`, `UNIQUE` |
| `email` | `VARCHAR(255)` | `NOT NULL`, `UNIQUE` |
| `password_hash` | `VARCHAR(255)` | `NOT NULL` |
| `full_name` | `VARCHAR(150)` | Optional |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |
| `updated_at` | `TIMESTAMP` | Auto-updated `ON UPDATE CURRENT_TIMESTAMP` |

Foreign Key: `role_id` references `roles(role_id)` (`ON DELETE RESTRICT ON UPDATE CASCADE`).

### 3.3 `categories`

Stores venue categories (supporting the 9 approved Bhubaneswar categories).

| Column | Data Type | Constraint |
|---|---|---|
| `category_id` | `INT` | Primary Key, Auto Increment |
| `category_name` | `VARCHAR(100)` | `NOT NULL`, `UNIQUE` |
| `description` | `VARCHAR(255)` | Optional |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

### 3.4 `places`

Stores information about places in Bhubaneswar.

| Column | Data Type | Constraint |
|---|---|---|
| `place_id` | `BIGINT` | Primary Key, Auto Increment |
| `category_id` | `INT` | Foreign Key, `NOT NULL` |
| `place_name` | `VARCHAR(200)` | `NOT NULL` |
| `description` | `TEXT` | Optional |
| `address` | `TEXT` | Optional |
| `latitude` | `DECIMAL(10,7)` | Optional, `CHECK` `-90` to `90` |
| `longitude` | `DECIMAL(10,7)` | Optional, `CHECK` `-180` to `180` |
| `min_price` | `DECIMAL(10,2)` | Optional |
| `max_price` | `DECIMAL(10,2)` | Optional, `CHECK (min_price <= max_price)` |
| `opening_hours` | `JSON` | Optional |
| `is_wheelchair_accessible` | `BOOLEAN` | Default `FALSE` |
| `has_parking` | `BOOLEAN` | Default `FALSE` |
| `has_restroom` | `BOOLEAN` | Default `FALSE` |
| `contact_number` | `VARCHAR(20)` | Optional |
| `website_url` | `VARCHAR(500)` | Optional |
| `average_rating` | `DECIMAL(3,2)` | Default `0.00`, `CHECK` `0` to `5` |
| `is_active` | `BOOLEAN` | Default `TRUE` |
| `is_hidden_gem` | `BOOLEAN` | `NOT NULL`, Default `FALSE`. Curated flag for Hidden Gems (added in `V3__place_hidden_gem_flag.sql`) |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |
| `updated_at` | `TIMESTAMP` | Auto-updated `ON UPDATE CURRENT_TIMESTAMP` |

Foreign Key: `category_id` references `categories(category_id)` (`ON DELETE RESTRICT ON UPDATE CASCADE`).

### 3.5 `place_images`

Stores images associated with places.

| Column | Data Type | Constraint |
|---|---|---|
| `image_id` | `BIGINT` | Primary Key, Auto Increment |
| `place_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `image_url` | `VARCHAR(500)` | `NOT NULL` |
| `caption` | `VARCHAR(255)` | Optional |
| `is_primary` | `BOOLEAN` | Default `FALSE` |
| `uploaded_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

Foreign Key: `place_id` references `places(place_id)` (`ON DELETE CASCADE ON UPDATE CASCADE`).

### 3.6 `reviews`

Stores reviews and ratings submitted by users.

| Column | Data Type | Constraint |
|---|---|---|
| `review_id` | `BIGINT` | Primary Key, Auto Increment |
| `user_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `place_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `rating` | `TINYINT` | `NOT NULL`, `CHECK (rating BETWEEN 1 AND 5)` |
| `review_text` | `TEXT` | Optional |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |
| `updated_at` | `TIMESTAMP` | Auto-updated `ON UPDATE CURRENT_TIMESTAMP` |

Foreign Keys: `user_id` references `users(user_id)` (`ON DELETE CASCADE`); `place_id` references `places(place_id)` (`ON DELETE CASCADE`).

Unique Constraint: `uq_user_place_review` (`user_id`, `place_id`) — one review per user per place.

### 3.7 `favorites`

Stores places saved by users.

| Column | Data Type | Constraint |
|---|---|---|
| `favorite_id` | `BIGINT` | Primary Key, Auto Increment |
| `user_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `place_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

Foreign Keys: `user_id` references `users(user_id)` (`ON DELETE CASCADE`); `place_id` references `places(place_id)` (`ON DELETE CASCADE`).

Unique Constraint: `uq_user_favorite` (`user_id`, `place_id`).

### 3.8 `user_preferences`

Stores user interests and category preferences.

| Column | Data Type | Constraint |
|---|---|---|
| `preference_id` | `BIGINT` | Primary Key, Auto Increment |
| `user_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `category_id` | `INT` | Foreign Key, `NOT NULL` |
| `preference_score` | `DECIMAL(4,2)` | Default `1.00`, `CHECK (preference_score >= 0)` |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

Foreign Keys: `user_id` references `users(user_id)` (`ON DELETE CASCADE`); `category_id` references `categories(category_id)` (`ON DELETE CASCADE`).

Unique Constraint: `uq_user_preference` (`user_id`, `category_id`).

### 3.9 `recommendation_interactions`

Tracks how users interact with recommended places.

| Column | Data Type | Constraint |
|---|---|---|
| `interaction_id` | `BIGINT` | Primary Key, Auto Increment |
| `user_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `place_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `interaction_type` | `VARCHAR(50)` | `NOT NULL` (e.g., `VIEWED`, `ACCEPTED`, `REJECTED`, `SAVED`) |
| `recommendation_source` | `VARCHAR(100)` | Optional |
| `interacted_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

Foreign Keys: `user_id` references `users(user_id)` (`ON DELETE CASCADE`); `place_id` references `places(place_id)` (`ON DELETE CASCADE`).

### 3.10 `itineraries`

Stores travel plans created by users.

| Column | Data Type | Constraint |
|---|---|---|
| `itinerary_id` | `BIGINT` | Primary Key, Auto Increment |
| `user_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `itinerary_name` | `VARCHAR(200)` | `NOT NULL` |
| `description` | `TEXT` | Optional |
| `travel_date` | `DATE` | Optional |
| `budget_min` | `DECIMAL(10,2)` | Optional |
| `budget_max` | `DECIMAL(10,2)` | Optional, `CHECK (budget_min <= budget_max)` |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |
| `updated_at` | `TIMESTAMP` | Auto-updated `ON UPDATE CURRENT_TIMESTAMP` |

Foreign Key: `user_id` references `users(user_id)` (`ON DELETE CASCADE`).

### 3.11 `itinerary_stops`

Stores individual places included in an itinerary.

| Column | Data Type | Constraint |
|---|---|---|
| `stop_id` | `BIGINT` | Primary Key, Auto Increment |
| `itinerary_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `place_id` | `BIGINT` | Foreign Key, `NOT NULL` |
| `stop_order` | `INT` | `NOT NULL`, `CHECK (stop_order > 0)` |
| `planned_arrival_time` | `TIME` | Optional |
| `planned_departure_time` | `TIME` | Optional, `CHECK (planned_departure_time >= planned_arrival_time)` |
| `notes` | `TEXT` | Optional |
| `created_at` | `TIMESTAMP` | Default `CURRENT_TIMESTAMP` |

Foreign Keys: `itinerary_id` references `itineraries(itinerary_id)` (`ON DELETE CASCADE`); `place_id` references `places(place_id)` (`ON DELETE RESTRICT`).

Unique Constraint: `uq_itinerary_stop_order` (`itinerary_id`, `stop_order`).

## 4. Relationships Between Tables

| Parent Table | Child Table | Relationship |
|---|---|---|
| `roles` | `users` | One-to-Many |
| `categories` | `places` | One-to-Many |
| `places` | `place_images` | One-to-Many |
| `users` | `reviews` | One-to-Many |
| `places` | `reviews` | One-to-Many |
| `users` | `favorites` | One-to-Many |
| `places` | `favorites` | One-to-Many |
| `users` | `user_preferences` | One-to-Many |
| `categories` | `user_preferences` | One-to-Many |
| `users` | `recommendation_interactions` | One-to-Many |
| `places` | `recommendation_interactions` | One-to-Many |
| `users` | `itineraries` | One-to-Many |
| `itineraries` | `itinerary_stops` | One-to-Many |
| `places` | `itinerary_stops` | One-to-Many |

## 5. Indexes

| Index | Table | Purpose |
|---|---|---|
| `idx_users_role` | `users` | Filter/join users by role |
| `idx_places_category` | `places` | Filter places by category |
| `idx_places_price` | `places` | Filter places by budget range |
| `idx_places_coordinates` | `places` | Search using coordinates |
| `idx_places_name` | `places` | Search places by name |
| `idx_images_place` | `place_images` | Retrieve images by place |
| `idx_reviews_place` | `reviews` | Retrieve reviews by place |
| `idx_reviews_user` | `reviews` | Retrieve reviews by user |
| `idx_favorites_user` | `favorites` | Retrieve favorites by user |
| `idx_preferences_user` | `user_preferences` | Retrieve preferences by user |
| `idx_interactions_user` | `recommendation_interactions` | Find interactions by user |
| `idx_interactions_place` | `recommendation_interactions` | Find interactions by place |
| `idx_itineraries_user` | `itineraries` | Retrieve user itineraries |
| `idx_stops_itinerary` | `itinerary_stops` | Retrieve stops by itinerary |
| `idx_stops_place` | `itinerary_stops` | Find itineraries containing a place |

## 6. Constraints and Data Integrity

- **Primary Keys** to uniquely identify records.
- **Foreign Keys** to maintain referential integrity.
- **UNIQUE** constraints to prevent duplicate reviews, favourites, preferences, or stop orders.
- **NOT NULL** constraints for mandatory fields.
- **CHECK** constraints to validate ratings, prices, coordinates, and itinerary ordering/times.
- **DEFAULT** values for selected fields.
- **ON DELETE CASCADE** where dependent records should be removed with their parent.
- **ON DELETE RESTRICT** to prevent deleting places still referenced by itinerary stops or categories still in use.
