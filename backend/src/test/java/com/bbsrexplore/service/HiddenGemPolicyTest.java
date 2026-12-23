package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.bbsrexplore.config.DiscoveryProperties;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Unit tests for Hidden Gem eligibility (Issue #14). No Spring context needed. */
class HiddenGemPolicyTest {

    private final DiscoveryProperties properties = new DiscoveryProperties();
    private final HiddenGemPolicy policy = new HiddenGemPolicy(properties);

    @Test
    void curatedHighlyRatedPlaceWithFewReviews_isEligible() {
        assertThat(policy.isEligible(true, new BigDecimal("4.60"), 3)).isTrue();
    }

    @Test
    void thresholdsAreInclusive() {
        // defaults: rating >= 4.0 and reviews <= 10
        assertThat(policy.isEligible(true, new BigDecimal("4.00"), 10)).isTrue();
    }

    @Test
    void placeThatIsNotCurated_isNotEligible() {
        assertThat(policy.isEligible(false, new BigDecimal("4.90"), 1)).isFalse();
    }

    @Test
    void ratingBelowMinimum_isNotEligible() {
        assertThat(policy.isEligible(true, new BigDecimal("3.99"), 1)).isFalse();
    }

    @Test
    void tooManyReviews_isNotEligible() {
        assertThat(policy.isEligible(true, new BigDecimal("4.90"), 11)).isFalse();
    }

    @Test
    void missingRating_isNotEligible() {
        assertThat(policy.isEligible(true, null, 0)).isFalse();
    }

    @Test
    void thresholdsAreConfigurable() {
        properties.getHiddenGem().setMinRating(new BigDecimal("4.5"));
        properties.getHiddenGem().setMaxReviews(2);

        assertThat(policy.isEligible(true, new BigDecimal("4.40"), 1)).isFalse();
        assertThat(policy.isEligible(true, new BigDecimal("4.50"), 3)).isFalse();
        assertThat(policy.isEligible(true, new BigDecimal("4.50"), 2)).isTrue();
    }
}
