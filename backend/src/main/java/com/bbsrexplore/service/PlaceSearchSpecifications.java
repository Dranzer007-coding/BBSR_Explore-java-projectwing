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
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("placeName")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern), cb.like(cb.lower(root.get("address")), pattern)));
            }
            if (categoryId != null) predicates.add(cb.equal(root.get("category").get("categoryId"), categoryId));
            if (minBudget != null) predicates.add(cb.or(cb.isNull(root.get("maxPrice")), cb.greaterThanOrEqualTo(root.get("maxPrice"), minBudget)));
            if (maxBudget != null) predicates.add(cb.or(cb.isNull(root.get("minPrice")), cb.lessThanOrEqualTo(root.get("minPrice"), maxBudget)));
            if (minRating != null) predicates.add(cb.greaterThanOrEqualTo(root.get("averageRating"), minRating));
            if (maxDistanceKm != null) {
                double latDelta = maxDistanceKm.doubleValue() / 110.574;
                double lonDelta = maxDistanceKm.doubleValue() / (111.320 * Math.max(0.01, Math.cos(Math.toRadians(latitude.doubleValue()))));
                predicates.add(cb.between(root.get("latitude"), latitude.subtract(BigDecimal.valueOf(latDelta)), latitude.add(BigDecimal.valueOf(latDelta))));
                predicates.add(cb.between(root.get("longitude"), longitude.subtract(BigDecimal.valueOf(lonDelta)), longitude.add(BigDecimal.valueOf(lonDelta))));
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
