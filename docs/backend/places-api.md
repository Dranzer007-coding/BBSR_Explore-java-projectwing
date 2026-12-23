# Places & Categories API (Module 4, Issue #12)

Base path: `/api/v1`. These endpoints are public, read-only `GET`s and follow
[`api-conventions.md`](./api-conventions.md): every response uses the standard
`ApiResponse` wrapper (`success`, `message`, `data`, `timestamp`) and page numbers start at zero.
Interactive docs are in Swagger UI (see `api-conventions.md`, section 8).

## GET /api/v1/places

Paginated list of **active** places (`is_active = TRUE`).

| Param        | Default | Notes                                                                 |
|--------------|---------|-----------------------------------------------------------------------|
| `page`       | `0`     | Zero-based, must be 0 or greater                                      |
| `size`       | `10`    | 1 to 50                                                               |
| `sort`       | `name`  | `name`, `rating`, `price` (minimum price), `newest`                   |
| `order`      | varies  | `asc` or `desc`. Defaults: name asc, rating desc, price asc, newest desc |
| `categoryId` | none    | Optional category filter |
| `keyword` | none | Case-insensitive match against name, description and address |
| `minBudget`, `maxBudget` | none | Inclusive price overlap filter; a missing stored bound is treated as unknown |
| `minRating` | none | Minimum average rating, from 0 to 5 |
| `latitude`, `longitude`, `maxDistanceKm` | none | All three are required together for an exact great-circle distance filter |
| `mood` | none | Repeatable/comma-separated mood tags; all requested tags must match |
| `amenity` | none | Repeatable/comma-separated amenity tags; all requested tags must match |
| `openNow` | `false` | Match venues whose current Bhubaneswar local time falls within today’s stored `HH:mm-HH:mm` range |

`data` is a `PageResponse<PlaceSummaryDto>`:

```json
{
  "success": true,
  "message": "Places retrieved successfully",
  "data": {
    "content": [{
      "id": 1, "name": "BOCCA Cafe",
      "categoryId": 1, "categoryName": "Cafés and restaurants",
      "address": "108/B, Janpath Road, Bhubaneswar 751001",
      "minPrice": 250.00, "maxPrice": 850.00,
      "averageRating": 4.50, "primaryImageUrl": "https://..."
    }],
    "page": 0, "size": 10, "totalElements": 33, "totalPages": 4,
    "first": true, "last": false
  },
  "timestamp": "2026-12-14T11:30:00"
}
```

Mood tags and amenity tags are stored in `place_mood_tags` and `place_amenities`; populate these
collections when curating venues. Unavailable opening hours do not match `openNow=true`.

## GET /api/v1/places/{id}

`data` is a `PlaceDetailDto`: category, location, price range, opening hours, amenities,
contact, images (primary first) and rating summary (`average`, `reviewCount`).

Optional data is flagged explicitly. Missing values are `null` and the flag is `false`:

| Field                               | Indicator                         |
|-------------------------------------|-----------------------------------|
| `contact.phone` / `contact.website` | `phoneAvailable` / `websiteAvailable` |
| `openingHours`                      | `openingHoursAvailable`           |
| `location.latitude` / `longitude`   | `location.coordinatesAvailable`   |
| `priceRange.min` / `max`            | `priceRange.available`            |

`openingHours` is the stored `opening_hours` JSON, for example
`{"monday": "10:00-22:00", ...}`. It is `null` when the hours are unknown.

## GET /api/v1/categories

All categories sorted by name. Each has `id`, `name`, `description` and `placeCount`
(active places only).

## Errors

Errors use the standard `ErrorResponse` (`success: false`, `message`, `status`, `timestamp`, `errors`).

| Status | When                                                                          |
|--------|-------------------------------------------------------------------------------|
| 404    | Place id does not exist or the place is inactive                              |
| 400    | Invalid `page`, `size`, `sort` or `order`, or a non-numeric parameter or id (see `errors`) |
