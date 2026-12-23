package com.bbsrexplore.service;

import com.bbsrexplore.config.DiscoveryProperties;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Decides whether a place qualifies as a Hidden Gem: it must be curated, highly rated
 * (at least the configured minimum) and not widely reviewed (at most the configured maximum).
 */
@Component
public class HiddenGemPolicy {

    private final DiscoveryProperties.HiddenGem config;

    public HiddenGemPolicy(DiscoveryProperties properties) {
        this.config = properties.getHiddenGem();
    }

    public boolean isEligible(boolean curated, BigDecimal averageRating, long reviewCount) {
        return curated
                && averageRating != null
                && averageRating.compareTo(config.getMinRating()) >= 0
                && reviewCount <= config.getMaxReviews();
    }
}
