package com.bbsrexplore.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RawLlmConstraintPayload(
        Integer budgetInr,
        Integer groupSize,
        Integer durationMinutes,
        String mood,
        List<String> categories,
        String location,
        String intent
) {}
