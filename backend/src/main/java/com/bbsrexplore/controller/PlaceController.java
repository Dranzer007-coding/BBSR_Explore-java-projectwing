package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.ErrorResponse;
import com.bbsrexplore.dto.PageResponse;
import com.bbsrexplore.dto.PlaceDetailDto;
import com.bbsrexplore.dto.PlaceSummaryDto;
import com.bbsrexplore.service.PlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/places")
@Tag(name = "Places", description = "Venue browsing, filtering and details")
public class PlaceController {
    private final PlaceService placeService;
    public PlaceController(PlaceService placeService) { this.placeService = placeService; }

    @Operation(summary = "List and filter active places", responses =
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Invalid search or pagination parameter",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))))
    @GetMapping
    public ApiResponse<PageResponse<PlaceSummaryDto>> getPlaces(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + PlaceService.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(required = false) String order,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minBudget,
            @RequestParam(required = false) BigDecimal maxBudget,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) BigDecimal latitude,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal maxDistanceKm,
            @RequestParam(required = false) List<String> mood,
            @RequestParam(required = false) List<String> amenity,
            @RequestParam(required = false) Boolean openNow) {
        return new ApiResponse<>(true, "Places retrieved successfully",
                placeService.searchPlaces(page, size, sort, order, keyword, categoryId,
                        minBudget, maxBudget, minRating, latitude, longitude, maxDistanceKm,
                        mood, amenity, openNow));
    }

    @Operation(summary = "Get full details of one place", responses =
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Place does not exist or is inactive",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))))
    @GetMapping("/{id}")
    public ApiResponse<PlaceDetailDto> getPlaceById(@PathVariable Long id) {
        return new ApiResponse<>(true, "Place retrieved successfully", placeService.getPlaceById(id));
    }
}
