package com.bbsrexplore.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Favorite;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.repository.CategoryRepository;
import com.bbsrexplore.repository.FavoriteRepository;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.RoleRepository;
import com.bbsrexplore.repository.UserRepository;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for GET /api/v1/places/trending and /hidden-gems (Issue #14).
 * Runs on the H2 test configuration; each test rolls back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = {
        "app.discovery.hidden-gem.min-rating=4.0",
        "app.discovery.hidden-gem.max-reviews=2"
})
class DiscoveryApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CategoryRepository categoryRepository;
    @Autowired PlaceRepository placeRepository;
    @Autowired RoleRepository roleRepository;
    @Autowired UserRepository userRepository;
    @Autowired FavoriteRepository favoriteRepository;
    @Autowired JdbcTemplate jdbc;

    // ---- fixtures ------------------------------------------------------

    private Category category;
    private Role role;

    private void setUpBasics() {
        category = categoryRepository.saveAndFlush(new Category("Discovery test", null));
        role = roleRepository.saveAndFlush(new Role("DISCOVERY_TEST_ROLE", "test"));
    }

    private User user(String name) {
        User user = new User();
        user.setRole(role);
        user.setUsername(name);
        user.setEmail(name + "@example.com");
        user.setPasswordHash("hash");
        return userRepository.saveAndFlush(user);
    }

    private Place place(String name, String rating, boolean active, boolean hiddenGem) {
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName(name);
        place.setAverageRating(new BigDecimal(rating));
        place.setActive(active);
        place.setHiddenGem(hiddenGem);
        return placeRepository.saveAndFlush(place);
    }

    private void review(User user, Place place, int rating, int daysAgo) {
        jdbc.update("insert into reviews (user_id, place_id, rating, created_at) values (?, ?, ?, ?)",
                user.getUserId(), place.getPlaceId(), rating,
                Timestamp.valueOf(LocalDateTime.now().minusDays(daysAgo)));
    }

    private void interaction(User user, Place place, String type, int daysAgo) {
        jdbc.update("insert into recommendation_interactions "
                        + "(user_id, place_id, interaction_type, interacted_at) values (?, ?, ?, ?)",
                user.getUserId(), place.getPlaceId(), type,
                Timestamp.valueOf(LocalDateTime.now().minusDays(daysAgo)));
    }

    private void favorite(User user, Place place) {
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setPlace(place);
        favoriteRepository.saveAndFlush(favorite);
    }

    /**
     * Expected Trending order:
     *   Buzzing Spot  (recent 5-star reviews, favorites, recent interactions)  highest
     *   Quiet Classic (4.9 overall, no activity)
     *   Old Fame      (4.5 overall, but its reviews and interactions are 90 days old)
     *   Rejected Only (1.0 overall, only REJECTED interactions, which do not count)
     * "Inactive Hot" has lots of activity but is inactive, so it must not appear.
     */
    private void seedTrendingData() {
        setUpBasics();
        User u1 = user("u1");
        User u2 = user("u2");
        User u3 = user("u3");

        Place buzzing = place("Buzzing Spot", "3.80", true, false);
        Place quiet = place("Quiet Classic", "4.90", true, false);
        Place oldFame = place("Old Fame", "4.50", true, false);
        Place rejected = place("Rejected Only", "1.00", true, false);
        Place inactiveHot = place("Inactive Hot", "5.00", false, false);

        for (User u : new User[] {u1, u2, u3}) {
            review(u, buzzing, 5, 2);
            review(u, oldFame, 5, 90);
            review(u, inactiveHot, 5, 1);
        }
        favorite(u1, buzzing);
        favorite(u2, buzzing);
        favorite(u1, inactiveHot);
        for (int i = 0; i < 4; i++) {
            interaction(u1, buzzing, "VIEWED", 1);
            interaction(u1, oldFame, "VIEWED", 90);
            interaction(u1, rejected, "REJECTED", 1);
            interaction(u1, inactiveHot, "VIEWED", 1);
        }
    }

    // ---- trending ------------------------------------------------------

    @Test
    void trending_ranksByRecentActivity_andIgnoresInactiveOldAndRejected() throws Exception {
        seedTrendingData();

        mvc.perform(get("/api/v1/places/trending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Trending places retrieved successfully"))
                .andExpect(jsonPath("$.data.totalElements").value(4))
                .andExpect(jsonPath("$.data.content[0].name").value("Buzzing Spot"))
                .andExpect(jsonPath("$.data.content[1].name").value("Quiet Classic"))
                .andExpect(jsonPath("$.data.content[2].name").value("Old Fame"))
                .andExpect(jsonPath("$.data.content[3].name").value("Rejected Only"));
    }

    @Test
    void trending_isPaginated() throws Exception {
        seedTrendingData();

        mvc.perform(get("/api/v1/places/trending").param("page", "1").param("size", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Rejected Only"))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.size").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(false))
                .andExpect(jsonPath("$.data.last").value(true));
    }

    @Test
    void trending_pageBeyondTheEnd_returnsEmptyContent() throws Exception {
        seedTrendingData();

        mvc.perform(get("/api/v1/places/trending").param("page", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(4));
    }

    @Test
    void trending_withNoPlaces_returnsAnEmptyPage() throws Exception {
        mvc.perform(get("/api/v1/places/trending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0))
                .andExpect(jsonPath("$.data.last").value(true));
    }

    @Test
    void trending_rejectsInvalidPaging_withStructured400() throws Exception {
        mvc.perform(get("/api/v1/places/trending").param("size", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("size must be between")));
        mvc.perform(get("/api/v1/places/trending").param("size", "51"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places/trending").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    // ---- hidden gems ---------------------------------------------------

    /**
     * Test config: min rating 4.0, max 2 reviews.
     *   Gem Two     curated, 4.8, 2 reviews  eligible (best rating)
     *   Gem One     curated, 4.6, 1 review   eligible
     *   Too Popular curated, 4.9, 3 reviews  too many reviews
     *   Low Rated   curated, 3.5, 0 reviews  rating too low
     *   Not Curated 4.7, 0 reviews           not curated
     *   Inactive Gem curated, 4.9, inactive  inactive
     */
    private void seedHiddenGemData() {
        setUpBasics();
        User u1 = user("g1");
        User u2 = user("g2");
        User u3 = user("g3");

        Place gemTwo = place("Gem Two", "4.80", true, true);
        Place gemOne = place("Gem One", "4.60", true, true);
        Place tooPopular = place("Too Popular", "4.90", true, true);
        place("Low Rated", "3.50", true, true);
        place("Not Curated", "4.70", true, false);
        place("Inactive Gem", "4.90", false, true);

        review(u1, gemTwo, 5, 5);
        review(u2, gemTwo, 5, 5);
        review(u1, gemOne, 5, 5);
        review(u1, tooPopular, 5, 5);
        review(u2, tooPopular, 5, 5);
        review(u3, tooPopular, 5, 5);
    }

    @Test
    void hiddenGems_returnsOnlyEligiblePlaces_bestRatedFirst() throws Exception {
        seedHiddenGemData();

        mvc.perform(get("/api/v1/places/hidden-gems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Hidden Gems retrieved successfully"))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content[0].name").value("Gem Two"))
                .andExpect(jsonPath("$.data.content[1].name").value("Gem One"));
    }

    @Test
    void hiddenGems_isPaginated() throws Exception {
        seedHiddenGemData();

        mvc.perform(get("/api/v1/places/hidden-gems").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Gem One"))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(false))
                .andExpect(jsonPath("$.data.last").value(true));
    }

    @Test
    void hiddenGems_whenNothingIsCurated_returnsAnEmptyPage() throws Exception {
        setUpBasics();
        place("Plain Place", "4.90", true, false);

        mvc.perform(get("/api/v1/places/hidden-gems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    void hiddenGems_rejectsInvalidPaging_withStructured400() throws Exception {
        mvc.perform(get("/api/v1/places/hidden-gems").param("size", "100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400));
    }

    // ---- routing -------------------------------------------------------

    @Test
    void placeDetailsEndpoint_stillWorksAlongsideTheNewPaths() throws Exception {
        setUpBasics();
        Place p = place("Plain Place", "4.00", true, false);

        mvc.perform(get("/api/v1/places/{id}", p.getPlaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Plain Place"));
    }
}
