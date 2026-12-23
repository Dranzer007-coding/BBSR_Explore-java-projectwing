package com.bbsrexplore.llm;

import com.bbsrexplore.dto.RawLlmConstraintPayload;
import com.bbsrexplore.dto.RecommendationRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class ConstraintValidator {

    public static final int MIN_BUDGET_INR = 0;
    public static final int MAX_BUDGET_INR = 100_000;
    public static final int MIN_GROUP_SIZE = 1;
    public static final int MAX_GROUP_SIZE = 50;
    public static final int MIN_DURATION_MINUTES = 15;
    public static final int MAX_DURATION_MINUTES = 1_440; // 24 hours
    private static final int MAX_CATEGORIES = 5;

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "temple", "park", "cafe", "restaurant", "museum",
            "heritage", "shopping", "nature", "lake", "entertainment", "street_food"
    );

    private static final Set<String> ALLOWED_INTENTS = Set.of(
            "discover_places", "plan_itinerary", "compare_options", "clarify"
    );

    public RecommendationRequest sanitize(RawLlmConstraintPayload raw) {
        if (raw == null) {
            return new RecommendationRequest(null, null, null, null, List.of(), null, "discover_places");
        }

        Integer budget = clamp(raw.budgetInr(), MIN_BUDGET_INR, MAX_BUDGET_INR);
        Integer groupSize = clamp(raw.groupSize(), MIN_GROUP_SIZE, MAX_GROUP_SIZE);
        Integer duration = clamp(raw.durationMinutes(), MIN_DURATION_MINUTES, MAX_DURATION_MINUTES);

        String mood = sanitizeText(raw.mood(), 50);
        if (mood != null) {
            mood = mood.toLowerCase(Locale.ROOT);
        }

        List<String> categories = sanitizeCategories(raw.categories());
        String location = sanitizeText(raw.location(), 100);
        String intent = sanitizeIntent(raw.intent());

        return new RecommendationRequest(budget, groupSize, duration, mood, categories, location, intent);
    }

    public List<String> findMissingCriticalConstraints(RecommendationRequest req) {
        List<String> missing = new ArrayList<>();
        if (req.budgetInr() == null) {
            missing.add("budgetInr");
        }
        if (req.durationMinutes() == null) {
            missing.add("durationMinutes");
        }
        if (req.location() == null || req.location().isBlank()) {
            missing.add("location");
        }
        return missing;
    }

    public String buildClarifyingQuestion(List<String> missing) {
        if (missing.isEmpty()) {
            return null;
        }
        List<String> prompts = new ArrayList<>();
        for (String field : missing) {
            switch (field) {
                case "budgetInr" -> prompts.add("your approximate budget (in ₹)");
                case "durationMinutes" -> prompts.add("how much time you have");
                case "location" -> prompts.add("which area or city you want to explore");
                default -> { /* ignore unknown */ }
            }
        }
        if (prompts.size() == 1) {
            return "Could you share " + prompts.get(0) + " so I can give better suggestions?";
        }
        String joined = String.join(", ", prompts.subList(0, prompts.size() - 1))
                + " and " + prompts.get(prompts.size() - 1);
        return "To narrow this down, could you share " + joined + "?";
    }

    private Integer clamp(Integer value, int min, int max) {
        if (value == null) {
            return null;
        }
        if (value < min) {
            return min;
        }
        return Math.min(value, max);
    }

    private List<String> sanitizeCategories(List<String> rawCategories) {
        if (rawCategories == null || rawCategories.isEmpty()) {
            return List.of();
        }
        Set<String> valid = new LinkedHashSet<>();
        for (String item : rawCategories) {
            String cleaned = sanitizeText(item, 40);
            if (cleaned == null) {
                continue;
            }
            String normalized = cleaned.toLowerCase(Locale.ROOT).replace(' ', '_');
            if (ALLOWED_CATEGORIES.contains(normalized)) {
                valid.add(normalized);
            }
            if (valid.size() >= MAX_CATEGORIES) {
                break;
            }
        }
        return new ArrayList<>(valid);
    }

    private String sanitizeIntent(String rawIntent) {
        String cleaned = sanitizeText(rawIntent, 60);
        if (cleaned == null) {
            return "discover_places";
        }
        String normalized = cleaned.toLowerCase(Locale.ROOT).replace(' ', '_');
        return ALLOWED_INTENTS.contains(normalized) ? normalized : "discover_places";
    }

    private String sanitizeText(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        String cleaned = value
                .replaceAll("[\\p{Cntrl}]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }
}
