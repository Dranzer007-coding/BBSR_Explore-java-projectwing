package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.bbsrexplore.config.DiscoveryProperties;
import org.junit.jupiter.api.Test;

/** Unit tests for the Trending ranking formula (Issue #14). No Spring context needed. */
class TrendingScorerTest {

    private final DiscoveryProperties properties = new DiscoveryProperties();
    private final TrendingScorer scorer = new TrendingScorer(properties);

    @Test
    void score_withNoActivity_equalsTheOverallRating() {
        assertThat(scorer.score(0, 0, 4.0, 0, 0)).isEqualTo(4.0);
    }

    @Test
    void score_followsTheDocumentedFormula() {
        // 1.0 * 5.0 * ln(1+3) + 1.0 * 3.8 + 1.0 * ln(1+2) + 0.5 * ln(1+4)
        double expected = 5.0 * Math.log(4) + 3.8 + Math.log(3) + 0.5 * Math.log(5);

        assertThat(scorer.score(5.0, 3, 3.8, 2, 4)).isCloseTo(expected, within(1e-9));
    }

    @Test
    void recentActivity_beatsAHigherButQuietOverallRating() {
        double quietClassic = scorer.score(0, 0, 4.9, 0, 0);
        double buzzingSpot = scorer.score(5.0, 3, 3.8, 2, 4);

        assertThat(buzzingSpot).isGreaterThan(quietClassic);
    }

    @Test
    void moreFavorites_rankHigher_whenEverythingElseIsEqual() {
        assertThat(scorer.score(4.0, 2, 4.0, 10, 0))
                .isGreaterThan(scorer.score(4.0, 2, 4.0, 1, 0));
    }

    @Test
    void recentRatingIsScaledByReviewVolume_soOneReviewDoesNotOutrankSteadyActivity() {
        double singleFiveStar = scorer.score(5.0, 1, 4.0, 0, 0);
        double steadyFourPointFive = scorer.score(4.5, 8, 4.0, 0, 0);

        assertThat(steadyFourPointFive).isGreaterThan(singleFiveStar);
    }

    @Test
    void weightsAreConfigurable() {
        properties.getTrending().setWeightFavorites(0.0);

        assertThat(scorer.score(4.0, 2, 4.0, 100, 0))
                .isEqualTo(scorer.score(4.0, 2, 4.0, 0, 0));
    }
}
