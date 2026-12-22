package com.bbsrexplore.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecommendationRequest(
        @Min(0) @Max(100000) Integer budgetInr,
        @Min(1) @Max(50) Integer groupSize,
        @Min(15) @Max(1440) Integer durationMinutes,
        @Size(max = 50) String mood,
        @Size(max = 10) List<@Size(max = 40) String> categories,
        @Size(max = 100) String location,
        @Size(max = 60) String intent
) {
    public RecommendationRequest {
        categories = categories == null ? List.of() : List.copyOf(categories);
    }
}
