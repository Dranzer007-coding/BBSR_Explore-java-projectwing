package com.bbsrexplore.service;

import com.bbsrexplore.config.DiscoveryProperties;
import org.springframework.stereotype.Component;

/**
 * Deterministic Trending score. Pure arithmetic with no database access, so it is easy to test.
 *
 * <pre>
 * score = wRecent    * recentAverageRating * ln(1 + recentReviewCount)
 *       + wOverall   * overallRating
 *       + wFavorites * ln(1 + favoritesCount)
 *       + wInteract  * ln(1 + recentInteractionCount)
 * </pre>
 *
 * Counts are damped with ln(1 + x) so one very busy place cannot dominate, and the recent rating
 * is scaled by recent review volume, so a single 5-star review does not outrank steady activity.
 * The weights come from {@link DiscoveryProperties}.
 */
@Component
public class TrendingScorer {

    private final DiscoveryProperties.Trending config;

    public TrendingScorer(DiscoveryProperties properties) {
        this.config = properties.getTrending();
    }

    public double score(double recentAverageRating, long recentReviewCount,
                        double overallRating, long favoritesCount, long recentInteractionCount) {
        double recent = recentAverageRating * Math.log1p(recentReviewCount);
        return config.getWeightRecentRating() * recent
                + config.getWeightOverallRating() * overallRating
                + config.getWeightFavorites() * Math.log1p(favoritesCount)
                + config.getWeightInteractions() * Math.log1p(recentInteractionCount);
    }
}
