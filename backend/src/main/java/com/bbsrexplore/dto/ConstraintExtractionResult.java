package com.bbsrexplore.dto;

import java.util.List;

public record ConstraintExtractionResult(
        RecommendationRequest request,
        boolean needsClarification,
        List<String> missingConstraints,
        String clarifyingQuestion,
        String conversationId
) {}
