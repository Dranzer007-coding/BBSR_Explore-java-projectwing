package com.bbsrexplore.llm;

import com.bbsrexplore.dto.RawLlmConstraintPayload;
import com.bbsrexplore.dto.RecommendationRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConstraintValidatorTest {

    private final ConstraintValidator validator = new ConstraintValidator();

    @Test
    void sanitizesValidMultiConstraintPayload() {
        RawLlmConstraintPayload raw = new RawLlmConstraintPayload(
                800, 4, 240, "Peaceful",
                List.of("park", "lake", "invalid_category"),
                "Bhubaneswar", "discover_places"
        );

        RecommendationRequest result = validator.sanitize(raw);

        assertEquals(800, result.budgetInr());
        assertEquals(4, result.groupSize());
        assertEquals(240, result.durationMinutes());
        assertEquals("peaceful", result.mood());
        assertEquals(List.of("park", "lake"), result.categories());
        assertEquals("Bhubaneswar", result.location());
        assertEquals("discover_places", result.intent());
        assertTrue(validator.findMissingCriticalConstraints(result).isEmpty());
    }

    @Test
    void clampsOutOfBoundsNumericValues() {
        RawLlmConstraintPayload raw = new RawLlmConstraintPayload(
                -500, 999, 5000, "calm\n\t",
                List.of("temple"), "Bhubaneswar", "unknown_intent"
        );

        RecommendationRequest result = validator.sanitize(raw);

        assertEquals(ConstraintValidator.MIN_BUDGET_INR, result.budgetInr());
        assertEquals(ConstraintValidator.MAX_GROUP_SIZE, result.groupSize());
        assertEquals(ConstraintValidator.MAX_DURATION_MINUTES, result.durationMinutes());
        assertEquals("calm", result.mood());
        assertEquals("discover_places", result.intent());
    }

    @Test
    void detectsMissingCriticalConstraintsAndBuildsQuestion() {
        RecommendationRequest incomplete = new RecommendationRequest(
                null, 2, null, "peaceful", List.of("cafe"), null, "discover_places"
        );

        List<String> missing = validator.findMissingCriticalConstraints(incomplete);
        String question = validator.buildClarifyingQuestion(missing);

        assertEquals(List.of("budgetInr", "durationMinutes", "location"), missing);
        assertNotNull(question);
        assertTrue(question.contains("budget"));
    }
}
