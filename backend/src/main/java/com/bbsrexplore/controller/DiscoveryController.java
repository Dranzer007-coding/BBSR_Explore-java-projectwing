package com.bbsrexplore.controller;

import com.bbsrexplore.dto.ApiResponse;
import com.bbsrexplore.dto.ErrorResponse;
import com.bbsrexplore.dto.PageResponse;
import com.bbsrexplore.dto.PlaceSummaryDto;
import com.bbsrexplore.service.DiscoveryService;
import com.bbsrexplore.service.PlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/places")
@Tag(name = "Discovery", description = "Trending places and Hidden Gems")
public class DiscoveryController {

    private final DiscoveryService discoveryService;

    public DiscoveryController(DiscoveryService discoveryService) {
        this.discoveryService = discoveryService;
    }

    @Operation(
            summary = "Trending places, ranked by a configurable score",
            description = "Score = recent rating x recent review volume + overall rating + favorites + "
                    + "recent interactions. See docs/backend/discovery-api.md for the exact formula.",
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid page or size",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))))
    @GetMapping("/trending")
    public ApiResponse<PageResponse<PlaceSummaryDto>> getTrending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + PlaceService.DEFAULT_PAGE_SIZE) int size) {

        return new ApiResponse<>(true, "Trending places retrieved successfully",
                discoveryService.getTrending(page, size));
    }

    @Operation(
            summary = "Hidden Gems: curated, highly rated places with few reviews",
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid page or size",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))))
    @GetMapping("/hidden-gems")
    public ApiResponse<PageResponse<PlaceSummaryDto>> getHiddenGems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + PlaceService.DEFAULT_PAGE_SIZE) int size) {

        return new ApiResponse<>(true, "Hidden Gems retrieved successfully",
                discoveryService.getHiddenGems(page, size));
    }
}
