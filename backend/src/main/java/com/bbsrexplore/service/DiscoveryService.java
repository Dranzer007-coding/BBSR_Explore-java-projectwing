package com.bbsrexplore.service;

import com.bbsrexplore.config.DiscoveryProperties;
import com.bbsrexplore.dto.PageResponse;
import com.bbsrexplore.dto.PlaceSummaryDto;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.repository.FavoriteRepository;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.RecommendationInteractionRepository;
import com.bbsrexplore.repository.ReviewRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the Trending and Hidden Gems lists. See {@link TrendingScorer} and {@link HiddenGemPolicy}. */
@Service
@Transactional(readOnly = true)
public class DiscoveryService {

    private final PlaceRepository placeRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;
    private final RecommendationInteractionRepository interactionRepository;
    private final PlaceService placeService;
    private final TrendingScorer trendingScorer;
    private final HiddenGemPolicy hiddenGemPolicy;
    private final DiscoveryProperties properties;

    public DiscoveryService(PlaceRepository placeRepository,
                            ReviewRepository reviewRepository,
                            FavoriteRepository favoriteRepository,
                            RecommendationInteractionRepository interactionRepository,
                            PlaceService placeService,
                            TrendingScorer trendingScorer,
                            HiddenGemPolicy hiddenGemPolicy,
                            DiscoveryProperties properties) {
        this.placeRepository = placeRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.interactionRepository = interactionRepository;
        this.placeService = placeService;
        this.trendingScorer = trendingScorer;
        this.hiddenGemPolicy = hiddenGemPolicy;
        this.properties = properties;
    }

    private record RecentRatings(double average, long count) {
        static final RecentRatings NONE = new RecentRatings(0, 0);
    }

    private record Scored(Place place, double score) { }

    public PageResponse<PlaceSummaryDto> getTrending(int page, int size) {
        validatePaging(page, size);
        DiscoveryProperties.Trending config = properties.getTrending();
        LocalDateTime since = LocalDateTime.now().minusDays(config.getWindowDays());

        Map<Long, RecentRatings> recent = new HashMap<>();
        for (Object[] row : reviewRepository.findRecentRatingStats(since)) {
            recent.put(((Number) row[0]).longValue(),
                    new RecentRatings(((Number) row[1]).doubleValue(), ((Number) row[2]).longValue()));
        }
        Map<Long, Long> favorites = toCountMap(favoriteRepository.countFavoritesPerPlace());
        Map<Long, Long> interactions = config.getInteractionTypes().isEmpty()
                ? Map.of()
                : toCountMap(interactionRepository.countInteractionsSince(since, config.getInteractionTypes()));

        List<Scored> scored = placeRepository.findAllByActiveTrue().stream()
                .map(place -> {
                    Long id = place.getPlaceId();
                    RecentRatings ratings = recent.getOrDefault(id, RecentRatings.NONE);
                    double score = trendingScorer.score(
                            ratings.average(), ratings.count(),
                            ratingOf(place),
                            favorites.getOrDefault(id, 0L),
                            interactions.getOrDefault(id, 0L));
                    return new Scored(place, score);
                })
                .toList();

        // Highest score first. Ties: better overall rating, then lower id, so the order is stable.
        Comparator<Scored> order = Comparator
                .comparingDouble((Scored s) -> s.score()).reversed()
                .thenComparing((Scored s) -> ratingOf(s.place()), Comparator.reverseOrder())
                .thenComparing((Scored s) -> s.place().getPlaceId());

        List<Place> ranked = scored.stream().sorted(order).map(Scored::place).toList();
        return pageOf(ranked, page, size);
    }

    public PageResponse<PlaceSummaryDto> getHiddenGems(int page, int size) {
        validatePaging(page, size);
        Map<Long, Long> reviewCounts = toCountMap(reviewRepository.countReviewsPerPlace());

        // Best rated first. Ties: fewer reviews (more "hidden"), then lower id.
        Comparator<Place> order = Comparator
                .comparing((Place p) -> ratingOf(p), Comparator.reverseOrder())
                .thenComparingLong((Place p) -> reviewCounts.getOrDefault(p.getPlaceId(), 0L))
                .thenComparing((Place p) -> p.getPlaceId());

        List<Place> ranked = placeRepository.findByActiveTrueAndHiddenGemTrue().stream()
                .filter(p -> hiddenGemPolicy.isEligible(
                        Boolean.TRUE.equals(p.getHiddenGem()),
                        p.getAverageRating(),
                        reviewCounts.getOrDefault(p.getPlaceId(), 0L)))
                .sorted(order)
                .toList();
        return pageOf(ranked, page, size);
    }

    // ---- helpers -------------------------------------------------------

    private void validatePaging(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("page must be 0 or greater");
        }
        if (size < 1 || size > PlaceService.MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + PlaceService.MAX_PAGE_SIZE);
        }
    }

    private PageResponse<PlaceSummaryDto> pageOf(List<Place> ranked, int page, int size) {
        long total = ranked.size();
        int totalPages = (int) Math.ceil((double) total / size);
        int from = (int) Math.min((long) page * size, total);
        int to = (int) Math.min((long) from + size, total);
        List<PlaceSummaryDto> content = placeService.summarize(ranked.subList(from, to));
        return new PageResponse<>(content, page, size, total, totalPages,
                page == 0, page >= totalPages - 1);
    }

    private static Map<Long, Long> toCountMap(List<Object[]> rows) {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : rows) {
            counts.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        return counts;
    }

    private static double ratingOf(Place place) {
        return place.getAverageRating() == null ? 0.0 : place.getAverageRating().doubleValue();
    }
}
