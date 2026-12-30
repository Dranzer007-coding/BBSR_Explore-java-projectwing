package com.bbsrexplore.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlaceServiceOpeningHoursTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void handlesLingarajTempleOpeningSlots() throws Exception {
        var hours = mapper.readTree("{\"monday\":\"05:00-12:30,15:30-21:00\"}");
        assertTrue(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T09:00:00+05:30")));
        assertFalse(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T12:30:00+05:30")));
        assertFalse(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T14:00:00+05:30")));
        assertTrue(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T15:30:00+05:30")));
        assertFalse(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T21:00:00+05:30")));
    }

    @Test
    void handlesOvernightAndMalformedSlots() throws Exception {
        var hours = mapper.readTree("{\"monday\":\"invalid,22:00-02:00\",\"tuesday\":\"closed\"}");
        assertTrue(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-21T23:00:00+05:30")));
        assertTrue(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-22T01:00:00+05:30")));
        assertFalse(PlaceService.isOpenAt(hours, ZonedDateTime.parse("2026-12-22T02:00:00+05:30")));
    }
}
