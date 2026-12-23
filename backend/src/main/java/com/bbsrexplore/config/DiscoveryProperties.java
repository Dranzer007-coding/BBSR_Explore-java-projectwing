package com.bbsrexplore.config;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Tunable settings for the Trending and Hidden Gems rankings.
 * Every value has a default, and can be overridden with app.discovery.* properties.
 */
@Component
@ConfigurationProperties(prefix = "app.discovery")
public class DiscoveryProperties {

    private final Trending trending = new Trending();
    private final HiddenGem hiddenGem = new HiddenGem();

    public Trending getTrending() {
        return trending;
    }

    public HiddenGem getHiddenGem() {
        return hiddenGem;
    }

    public static class Trending {

        /** Only reviews and interactions from this many days back count as "recent". */
        private int windowDays = 30;
        private double weightRecentRating = 1.0;
        private double weightOverallRating = 1.0;
        private double weightFavorites = 1.0;
        private double weightInteractions = 0.5;
        /** Interaction types that count towards Trending (REJECTED is deliberately left out). */
        private List<String> interactionTypes = List.of("VIEWED", "SAVED", "ACCEPTED");

        public int getWindowDays() { return windowDays; }
        public void setWindowDays(int windowDays) { this.windowDays = windowDays; }
        public double getWeightRecentRating() { return weightRecentRating; }
        public void setWeightRecentRating(double v) { this.weightRecentRating = v; }
        public double getWeightOverallRating() { return weightOverallRating; }
        public void setWeightOverallRating(double v) { this.weightOverallRating = v; }
        public double getWeightFavorites() { return weightFavorites; }
        public void setWeightFavorites(double v) { this.weightFavorites = v; }
        public double getWeightInteractions() { return weightInteractions; }
        public void setWeightInteractions(double v) { this.weightInteractions = v; }
        public List<String> getInteractionTypes() { return interactionTypes; }
        public void setInteractionTypes(List<String> interactionTypes) { this.interactionTypes = interactionTypes; }
    }

    public static class HiddenGem {

        /** Minimum stored average rating for a curated place to qualify. */
        private BigDecimal minRating = new BigDecimal("4.0");
        /** Maximum number of reviews: a "hidden" gem has not been widely reviewed yet. */
        private long maxReviews = 10;

        public BigDecimal getMinRating() { return minRating; }
        public void setMinRating(BigDecimal minRating) { this.minRating = minRating; }
        public long getMaxReviews() { return maxReviews; }
        public void setMaxReviews(long maxReviews) { this.maxReviews = maxReviews; }
    }
}
