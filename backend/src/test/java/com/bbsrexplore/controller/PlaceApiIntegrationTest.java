package com.bbsrexplore.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.PlaceImage;
import com.bbsrexplore.repository.CategoryRepository;
import com.bbsrexplore.repository.PlaceImageRepository;
import com.bbsrexplore.repository.PlaceRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the place listing, details and category APIs (Issue #12).
 * Uses the H2 test configuration from src/test/resources; each test rolls back.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PlaceApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired CategoryRepository categoryRepository;
    @Autowired PlaceRepository placeRepository;
    @Autowired PlaceImageRepository placeImageRepository;
    @Autowired JdbcTemplate jdbc;

    // ---- fixtures ------------------------------------------------------

    private Category category(String name) {
        return categoryRepository.saveAndFlush(new Category(name, null));
    }

    private Place place(Category category, String name, String rating, boolean active) {
        Place place = new Place();
        place.setCategory(category);
        place.setPlaceName(name);
        place.setAverageRating(new BigDecimal(rating));
        place.setActive(active);
        return placeRepository.saveAndFlush(place);
    }

    private void image(Place place, String url, boolean primary) {
        PlaceImage image = new PlaceImage();
        image.setPlace(place);
        image.setImageUrl(url);
        image.setPrimary(primary);
        placeImageRepository.saveAndFlush(image);
    }

    // ---- listing & pagination -----------------------------------------

    @Test
    void getPlaces_returnsOnlyActivePlaces_andPaginates() throws Exception {
        Category c = category("Temples");
        place(c, "Alpha", "4.50", true);
        place(c, "Bravo", "3.00", true);
        place(c, "Charlie", "4.90", true);
        place(c, "Delta", "5.00", false); // inactive, must not appear

        mvc.perform(get("/api/v1/places").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Places retrieved successfully"))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].name").value("Alpha"))
                .andExpect(jsonPath("$.data.content[1].name").value("Bravo"))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.first").value(true))
                .andExpect(jsonPath("$.data.last").value(false));

        mvc.perform(get("/api/v1/places").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Charlie"))
                .andExpect(jsonPath("$.data.last").value(true));
    }

    @Test
    void getPlaces_sortsByRating_descendingByDefault_andAscendingOnRequest() throws Exception {
        Category c = category("Food");
        place(c, "Alpha", "4.50", true);
        place(c, "Bravo", "3.00", true);
        place(c, "Charlie", "4.90", true);

        mvc.perform(get("/api/v1/places").param("sort", "rating"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Charlie"))
                .andExpect(jsonPath("$.data.content[2].name").value("Bravo"));

        mvc.perform(get("/api/v1/places").param("sort", "rating").param("order", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Bravo"));
    }

    @Test
    void getPlaces_filtersByCategory_andIncludesPrimaryImage() throws Exception {
        Category temples = category("Temples");
        Category food = category("Food");
        Place lingaraj = place(temples, "Lingaraj", "4.80", true);
        place(food, "Dalma House", "4.10", true);
        image(lingaraj, "https://img.example/secondary.jpg", false);
        image(lingaraj, "https://img.example/primary.jpg", true);

        mvc.perform(get("/api/v1/places").param("categoryId", String.valueOf(temples.getCategoryId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Lingaraj"))
                .andExpect(jsonPath("$.data.content[0].categoryName").value("Temples"))
                .andExpect(jsonPath("$.data.content[0].primaryImageUrl").value("https://img.example/primary.jpg"));
    }

    @Test
    void getPlaces_rejectsInvalidParameters_withStructured400() throws Exception {
        mvc.perform(get("/api/v1/places").param("sort", "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("sort must be one of")));
        mvc.perform(get("/api/v1/places").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places").param("size", "51")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places").param("order", "sideways")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/v1/places").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.page").exists());
    }

    // ---- details -------------------------------------------------------

    @Test
    void getPlaceById_returnsFullPlace_withImagesAmenitiesHoursAndRatingSummary() throws Exception {
        Category c = category("Temples");
        Place p = place(c, "Lingaraj Temple", "4.50", true);
        p.setDescription("Ancient temple");
        p.setAddress("Old Town, Bhubaneswar");
        p.setLatitude(new BigDecimal("20.2382000"));
        p.setLongitude(new BigDecimal("85.8338000"));
        p.setMinPrice(new BigDecimal("0.00"));
        p.setMaxPrice(new BigDecimal("50.00"));
        p.setOpeningHours("{\"monday\": \"06:00-20:00\", \"tuesday\": \"06:00-20:00\"}");
        p.setHasParking(true);
        p.setContactNumber("+911234567890");
        p.setWebsiteUrl("https://example.org");
        placeRepository.saveAndFlush(p);

        image(p, "https://img.example/second.jpg", false);
        image(p, "https://img.example/main.jpg", true);

        jdbc.update("insert into roles (role_name) values ('USER')");
        Integer roleId = jdbc.queryForObject("select role_id from roles where role_name = 'USER'", Integer.class);
        jdbc.update("insert into users (role_id, username, email, password_hash) values (?, ?, ?, ?)",
                roleId, "u1", "u1@example.com", "hash");
        Long userId = jdbc.queryForObject("select user_id from users where username = 'u1'", Long.class);
        jdbc.update("insert into reviews (user_id, place_id, rating) values (?, ?, ?)", userId, p.getPlaceId(), 5);

        mvc.perform(get("/api/v1/places/{id}", p.getPlaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(p.getPlaceId()))
                .andExpect(jsonPath("$.data.name").value("Lingaraj Temple"))
                .andExpect(jsonPath("$.data.category.name").value("Temples"))
                .andExpect(jsonPath("$.data.location.address").value("Old Town, Bhubaneswar"))
                .andExpect(jsonPath("$.data.location.coordinatesAvailable").value(true))
                .andExpect(jsonPath("$.data.priceRange.available").value(true))
                .andExpect(jsonPath("$.data.openingHoursAvailable").value(true))
                .andExpect(jsonPath("$.data.openingHours.monday").value("06:00-20:00"))
                .andExpect(jsonPath("$.data.amenities.parking").value(true))
                .andExpect(jsonPath("$.data.amenities.restroom").value(false))
                .andExpect(jsonPath("$.data.contact.phoneAvailable").value(true))
                .andExpect(jsonPath("$.data.contact.website").value("https://example.org"))
                .andExpect(jsonPath("$.data.images.length()").value(2))
                .andExpect(jsonPath("$.data.images[0].primary").value(true))
                .andExpect(jsonPath("$.data.rating.average").value(4.5))
                .andExpect(jsonPath("$.data.rating.reviewCount").value(1));
    }

    @Test
    void getPlaceById_flagsMissingOptionalFields() throws Exception {
        Place p = place(category("Parks"), "Bare Place", "0.00", true);

        mvc.perform(get("/api/v1/places/{id}", p.getPlaceId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.contact.phoneAvailable").value(false))
                .andExpect(jsonPath("$.data.contact.phone").doesNotExist())
                .andExpect(jsonPath("$.data.contact.websiteAvailable").value(false))
                .andExpect(jsonPath("$.data.openingHoursAvailable").value(false))
                .andExpect(jsonPath("$.data.openingHours").doesNotExist())
                .andExpect(jsonPath("$.data.location.coordinatesAvailable").value(false))
                .andExpect(jsonPath("$.data.priceRange.available").value(false))
                .andExpect(jsonPath("$.data.images.length()").value(0))
                .andExpect(jsonPath("$.data.rating.reviewCount").value(0));
    }


    @Test
    void getPlaces_combinesKeywordBudgetRatingMoodAndAmenityFilters() throws Exception {
        Category c = category("Food");
        Place match = place(c, "Quiet Garden Cafe", "4.60", true);
        match.setMinPrice(new BigDecimal("100"));
        match.setMaxPrice(new BigDecimal("300"));
        match.setMoodTags(java.util.Set.of("quiet"));
        match.setAmenities(java.util.Set.of("wifi", "seating"));
        placeRepository.saveAndFlush(match);
        Place excluded = place(c, "Quiet Expensive Cafe", "4.90", true);
        excluded.setMinPrice(new BigDecimal("700"));
        placeRepository.saveAndFlush(excluded);

        mvc.perform(get("/api/v1/places").param("keyword", "garden")
                        .param("minBudget", "50").param("maxBudget", "350")
                        .param("minRating", "4.5").param("mood", " ", "quiet")
                        .param("amenity", "", "wifi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Quiet Garden Cafe"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void getPlaces_returnsEmptyPageForNonMatchingFilters() throws Exception {
        mvc.perform(get("/api/v1/places").param("keyword", "no such place"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0));
    }

    @Test
    void getPlaces_filtersByExactMaximumDistanceBeforePagination() throws Exception {
        Category c = category("Parks");
        Place near = place(c, "Nearby Park", "4.20", true);
        near.setLatitude(new BigDecimal("20.2961"));
        near.setLongitude(new BigDecimal("85.8245"));
        placeRepository.saveAndFlush(near);
        Place far = place(c, "Far Park", "4.80", true);
        far.setLatitude(new BigDecimal("21.2961"));
        far.setLongitude(new BigDecimal("85.8245"));
        placeRepository.saveAndFlush(far);

        mvc.perform(get("/api/v1/places").param("latitude", "20.2961")
                        .param("longitude", "85.8245").param("maxDistanceKm", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Nearby Park"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void getPlaces_includesPlacesJustInsideDistanceBoundary() throws Exception {
        Place p = place(category("Parks"), "Boundary Park", "4.20", true);
        p.setLatitude(new BigDecimal("20.2961"));
        p.setLongitude(new BigDecimal("85.83408"));
        placeRepository.saveAndFlush(p);

        mvc.perform(get("/api/v1/places").param("latitude", "20.2961")
                        .param("longitude", "85.8245").param("maxDistanceKm", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].name").value("Boundary Park"));
    }

    @Test
    void getPlaces_treatsKeywordWildcardsAsLiteralCharacters() throws Exception {
        Category c = category("Food");
        place(c, "Cafe 100%", "4.00", true);
        place(c, "Other Cafe", "4.00", true);
        mvc.perform(get("/api/v1/places").param("keyword", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Cafe 100%"));
    }

    @Test
    void getPlaces_handlesLargePageWithPostFilters() throws Exception {
        mvc.perform(get("/api/v1/places").param("page", "2147483647")
                        .param("size", "50").param("openNow", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0));
    }

    @Test
    void getPlaces_openNowMatchesTodaysHoursAndExcludesClosedPlaces() throws Exception {
        Category c = category("Cafes");
        java.time.ZoneId zone = java.time.ZoneId.of("Asia/Kolkata");
        java.time.LocalTime now = java.time.LocalTime.now(zone);
        String range = now.minusHours(1).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                + "-" + now.plusHours(1).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
        String day = java.time.LocalDate.now(zone).getDayOfWeek().name().toLowerCase(java.util.Locale.ROOT);
        Place open = place(c, "Open Cafe", "4.20", true);
        open.setOpeningHours("{\"" + day + "\":\"" + range + "\"}");
        placeRepository.saveAndFlush(open);
        Place closed = place(c, "Closed Cafe", "4.80", true);
        closed.setOpeningHours("{\"" + day + "\":\"closed\"}");
        placeRepository.saveAndFlush(closed);

        mvc.perform(get("/api/v1/places").param("openNow", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].name").value("Open Cafe"));
    }
    // ---- 404 / 400 handling -------------------------------------------

    @Test
    void getPlaceById_returnsStructured404_forUnknownId() throws Exception {
        mvc.perform(get("/api/v1/places/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Place not found with id: 999999"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void getPlaceById_returns404_forInactivePlace() throws Exception {
        Place p = place(category("Closed"), "Gone", "1.00", false);
        mvc.perform(get("/api/v1/places/{id}", p.getPlaceId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getPlaceById_returnsStructured400_forNonNumericId() throws Exception {
        mvc.perform(get("/api/v1/places/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.id").exists());
    }

    // ---- categories ----------------------------------------------------

    @Test
    void getCategories_returnsAllWithActivePlaceCounts_sortedByName() throws Exception {
        Category temples = category("Temples");
        category("Food");
        place(temples, "A", "4.00", true);
        place(temples, "B", "4.00", true);
        place(temples, "C", "4.00", false); // inactive, not counted

        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("Food"))
                .andExpect(jsonPath("$.data[0].placeCount").value(0))
                .andExpect(jsonPath("$.data[1].name").value("Temples"))
                .andExpect(jsonPath("$.data[1].placeCount").value(2));
    }
}


