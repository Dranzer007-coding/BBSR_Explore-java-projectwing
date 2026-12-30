package com.bbsrexplore.service;

import com.bbsrexplore.entity.Place;
import jakarta.persistence.criteria.JoinType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class PlaceSearchSpecifications {
    private PlaceSearchSpecifications() { }

    public static Specification<Place> filters(String keyword, Integer categoryId,
            BigDecimal minBudget, BigDecimal maxBudget, BigDecimal minRating,
            BigDecimal latitude, BigDecimal longitude, BigDecimal maxDistanceKm,
            List<String> moods, List<String> amenities) {
        return (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.isTrue(root.get("active")));
            if (keyword != null && !keyword.isBlank()) {
                String literal = keyword.trim().toLowerCase(Locale.ROOT)
                        .replace("!", "!!").replace("%", "!%").replace("_", "!_");
                String pattern = "%" + literal + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("placeName")), pattern, '!'),
                        cb.like(cb.lower(root.get("description")), pattern, '!'),
                        cb.like(cb.lower(root.get("address")), pattern, '!')));
            }
            if (categoryId != null) predicates.add(cb.equal(root.get("category").get("categoryId"), categoryId));
            if (minBudget != null) predicates.add(cb.or(cb.isNull(root.get("maxPrice")), cb.greaterThanOrEqualTo(root.get("maxPrice"), minBudget)));
            if (maxBudget != null) predicates.add(cb.or(cb.isNull(root.get("minPrice")), cb.lessThanOrEqualTo(root.get("minPrice"), maxBudget)));
            if (minRating != null) predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), minRating));
            if (maxDistanceKm != null) {
                // Use the same sphere as the final distance check. Expand slightly to
                // include boundary points despite floating point rounding.
                double angle = maxDistanceKm.doubleValue() / 6371.0;
                if (angle < Math.PI) {
                    double lat = Math.toRadians(latitude.doubleValue());
                    double latDelta = Math.toDegrees(angle) + 1e-9;
                    predicates.add(cb.between(root.get("latitude"),
                            BigDecimal.valueOf(Math.max(-90, latitude.doubleValue() - latDelta)),
                            BigDecimal.valueOf(Math.min(90, latitude.doubleValue() + latDelta))));
                    if (Math.abs(lat) + angle < Math.PI / 2) {
                        double lonDelta = Math.toDegrees(Math.asin(Math.min(1, Math.sin(angle) / Math.cos(lat)))) + 1e-9;
                        double low = longitude.doubleValue() - lonDelta;
                        double high = longitude.doubleValue() + lonDelta;
                        if (low < -180) {
                            predicates.add(cb.or(cb.greaterThanOrEqualTo(root.get("longitude"), BigDecimal.valueOf(low + 360)),
                                    cb.lessThanOrEqualTo(root.get("longitude"), BigDecimal.valueOf(high))));
                        } else if (high > 180) {
                            predicates.add(cb.or(cb.greaterThanOrEqualTo(root.get("longitude"), BigDecimal.valueOf(low)),
                                    cb.lessThanOrEqualTo(root.get("longitude"), BigDecimal.valueOf(high - 360))));
                        } else {
                            predicates.add(cb.between(root.get("longitude"), BigDecimal.valueOf(low), BigDecimal.valueOf(high)));
                        }
                    }
                }
            }
            if (moods != null) for (String mood : moods) {
                if (mood == null || mood.isBlank()) continue;
                var sub = query.subquery(Long.class); var tag = sub.from(Place.class);
                sub.select(tag.get("placeId")).where(cb.equal(tag.get("placeId"), root.get("placeId")),
                        cb.equal(cb.lower(tag.join("moodTags", JoinType.INNER)), mood.trim().toLowerCase(Locale.ROOT)));
                predicates.add(cb.exists(sub));
            }
            if (amenities != null) for (String amenity : amenities) {
                if (amenity == null || amenity.isBlank()) continue;
                var sub = query.subquery(Long.class); var tag = sub.from(Place.class);
                sub.select(tag.get("placeId")).where(cb.equal(tag.get("placeId"), root.get("placeId")),
                        cb.equal(cb.lower(tag.join("amenities", JoinType.INNER)), amenity.trim().toLowerCase(Locale.ROOT)));
                predicates.add(cb.exists(sub));
            }
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}
