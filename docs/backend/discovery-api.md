# Trending places & Hidden Gems API (Module 4, Issue #14)

Base path: `/api/v1/places`. Both endpoints are public, read-only `GET`s. They follow
[`api-conventions.md`](./api-conventions.md): responses use the `ApiResponse` wrapper, lists use
`PageResponse`, page numbers start at zero, and every list item is the same `PlaceSummaryDto` used
by `GET /api/v1/places` (see [`places-api.md`](./places-api.md)).

| Param  | Default | Notes   |
|--------|---------|---------|
| `page` | `0`     | 0 or greater |
| `size` | `10`    | 1 to 50 |

An invalid `page` or `size` returns a structured `400`. Only active places are ever returned.

## GET /api/v1/places/trending

Places ranked by a deterministic score, highest first.

```
score = wRecent    * recentAverageRating * ln(1 + recentReviewCount)
      + wOverall   * overallRating
      + wFavorites * ln(1 + favoritesCount)
      + wInteract  * ln(1 + recentInteractionCount)
```

| Term                     | Source                                                                  |
|--------------------------|-------------------------------------------------------------------------|
| `recentAverageRating`, `recentReviewCount` | `reviews` created in the last `window-days` days      |
| `overallRating`          | `places.average_rating`                                                 |
| `favoritesCount`         | rows in `favorites` for the place (all time)                            |
| `recentInteractionCount` | `recommendation_interactions` in the last `window-days` days, only for the configured interaction types |

Counts use `ln(1 + x)` so one very busy place cannot dominate, and the recent rating is scaled by recent
review volume so a single 5-star review does not outrank steady activity. A place with no recent
activity scores its overall rating only.

Ties are broken by higher overall rating, then lower place id, so the order is stable.

Worked example with the default weights: a place with 3 recent reviews averaging 5.0, overall rating 3.8,
2 favorites and 4 recent interactions scores
`5.0 * ln 4 + 3.8 + ln 3 + 0.5 * ln 5` = about 12.6, which beats a quiet place rated 4.9 with no activity (4.9).

## GET /api/v1/places/hidden-gems

Lesser-known places worth highlighting. A place qualifies when **all** of these hold:

1. it is active and curated (`places.is_hidden_gem = TRUE`),
2. `average_rating >= min-rating`, and
3. its number of reviews is at most `max-reviews`.

Results are ordered by rating (highest first), then by fewer reviews, then by place id.

The flag defaults to `FALSE` for every place, so this endpoint returns an empty list until venues
are curated, for example:

```sql
UPDATE places SET is_hidden_gem = TRUE WHERE place_name = '...';
```

## Configuration

All values are optional. Defaults are listed in `application.properties` and can be overridden with
`app.discovery.*` properties or environment variables.

| Property                                        | Default                | Meaning |
|-------------------------------------------------|------------------------|---------|
| `app.discovery.trending.window-days`            | `30`                   | How far back "recent" reaches |
| `app.discovery.trending.weight-recent-rating`   | `1.0`                  | `wRecent` |
| `app.discovery.trending.weight-overall-rating`  | `1.0`                  | `wOverall` |
| `app.discovery.trending.weight-favorites`       | `1.0`                  | `wFavorites` |
| `app.discovery.trending.weight-interactions`    | `0.5`                  | `wInteract` |
| `app.discovery.trending.interaction-types`      | `VIEWED,SAVED,ACCEPTED`| Interaction types that count (`REJECTED` does not) |
| `app.discovery.hidden-gem.min-rating`           | `4.0`                  | Minimum average rating |
| `app.discovery.hidden-gem.max-reviews`          | `10`                   | Maximum review count |

## Notes

- Trending and Hidden Gems are computed on request over all active places and paginated in memory. That is
  fine for a city-sized dataset. If the catalogue grows large, move the aggregation into the database or cache it.
- Schema: migration `V3__place_hidden_gem_flag.sql` adds `places.is_hidden_gem`.
