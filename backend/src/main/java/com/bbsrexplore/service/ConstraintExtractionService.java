package com.bbsrexplore.service;

import com.bbsrexplore.dto.ConstraintExtractionResult;
import com.bbsrexplore.dto.RawLlmConstraintPayload;
import com.bbsrexplore.dto.RecommendationRequest;
import com.bbsrexplore.llm.ConstraintValidator;
import com.bbsrexplore.llm.ConversationContextStore;
import com.bbsrexplore.llm.LlmClient;
import com.bbsrexplore.llm.LlmResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ConstraintExtractionService {

    private static final Logger log = LoggerFactory.getLogger(ConstraintExtractionService.class);

    private static final String EXTRACTION_SYSTEM_PROMPT = """
            You are a strict JSON extraction engine for an exploration app in Bhubaneswar, India.
            Extract exploration constraints from the user message and recent conversation context.
            Return ONLY valid JSON matching this exact schema, with no markdown or commentary:
            {
              "budgetInr": integer or null,
              "groupSize": integer or null,
              "durationMinutes": integer or null,
              "mood": string or null,
              "categories": array of strings from [temple, park, cafe, restaurant, museum, heritage, shopping, nature, lake, entertainment, street_food],
              "location": string or null,
              "intent": one of [discover_places, plan_itinerary, compare_options, clarify]
            }
            Rules:
            - Convert hours to minutes (e.g., "four hours" -> 240).
            - Count the user + companions for groupSize (e.g., "three friends" with user -> 4).
            - Use null for any field not explicitly stated or clearly implied.
            """;

    private final LlmClient llmClient;
    private final ConstraintValidator validator;
    private final ConversationContextStore contextStore;
    private final ObjectMapper objectMapper;

    public ConstraintExtractionService(
            LlmClient llmClient,
            ConstraintValidator validator,
            ConversationContextStore contextStore,
            ObjectMapper objectMapper
    ) {
        this.llmClient = llmClient;
        this.validator = validator;
        this.contextStore = contextStore;
        this.objectMapper = objectMapper;
    }

    public ConstraintExtractionResult extract(String userMessage, String conversationId) {
        String convId = (conversationId == null || conversationId.isBlank())
                ? UUID.randomUUID().toString()
                : conversationId;

        List<ConversationContextStore.Turn> history = contextStore.getHistory(convId);
        String prompt = buildPrompt(history, userMessage);

        LlmResult llmResult = llmClient.generateReply(prompt);
        String rawText = (llmResult != null && !llmResult.fallback()) ? llmResult.reply() : null;

        RawLlmConstraintPayload parsed = parseSafely(rawText);
        RecommendationRequest sanitized = validator.sanitize(parsed);

        List<String> missing = validator.findMissingCriticalConstraints(sanitized);
        String clarifyingQuestion = validator.buildClarifyingQuestion(missing);

        contextStore.append(convId, "user", userMessage);
        contextStore.append(convId, "assistant", clarifyingQuestion != null
                ? clarifyingQuestion
                : "Extracted constraints successfully.");

        return new ConstraintExtractionResult(
                sanitized,
                !missing.isEmpty(),
                missing,
                clarifyingQuestion,
                convId
        );
    }

    private String buildPrompt(List<ConversationContextStore.Turn> history, String userMessage) {
        StringBuilder sb = new StringBuilder(EXTRACTION_SYSTEM_PROMPT);
        if (!history.isEmpty()) {
            sb.append("\nRecent conversation:\n");
            for (ConversationContextStore.Turn turn : history) {
                sb.append(turn.role()).append(": ").append(turn.text()).append('\n');
            }
        }
        sb.append("\nCurrent user message:\n").append(userMessage == null ? "" : userMessage);
        return sb.toString();
    }

    private RawLlmConstraintPayload parseSafely(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return null;
        }
        String cleaned = stripCodeFences(rawText.trim());
        try {
            return objectMapper.readValue(cleaned, RawLlmConstraintPayload.class);
        } catch (Exception ex) {
            log.warn("Failed to parse LLM constraint JSON; falling back to empty constraints: {}", ex.getMessage());
            return null;
        }
    }

    private String stripCodeFences(String text) {
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            int lastFence = text.lastIndexOf("```");
            if (firstNewline > 0 && lastFence > firstNewline) {
                return text.substring(firstNewline + 1, lastFence).trim();
            }
        }
        return text;
    }
}
