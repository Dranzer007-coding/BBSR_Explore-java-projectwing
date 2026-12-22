package com.bbsrexplore.llm;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationContextStore {

    private static final int MAX_TURNS = 6;
    private static final long TTL_SECONDS = 1800; // 30 minutes

    public record Turn(String role, String text) {}

    private record Entry(Deque<Turn> turns, Instant lastUpdated) {}

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    public List<Turn> getHistory(String conversationId) {
        if (conversationId == null || conversationId.isBlank()) {
            return List.of();
        }
        Entry entry = store.get(conversationId);
        if (entry == null) {
            return List.of();
        }
        if (Instant.now().minusSeconds(TTL_SECONDS).isAfter(entry.lastUpdated())) {
            store.remove(conversationId);
            return List.of();
        }
        synchronized (entry.turns()) {
            return new ArrayList<>(entry.turns());
        }
    }

    public void append(String conversationId, String role, String text) {
        if (conversationId == null || conversationId.isBlank() || text == null || text.isBlank()) {
            return;
        }
        String sanitized = text.length() > 500 ? text.substring(0, 500) : text;
        store.compute(conversationId, (id, existing) -> {
            Deque<Turn> deque = existing != null ? existing.turns() : new ArrayDeque<>();
            synchronized (deque) {
                deque.addLast(new Turn(role, sanitized));
                while (deque.size() > MAX_TURNS) {
                    deque.removeFirst();
                }
            }
            return new Entry(deque, Instant.now());
        });
    }

    public void clear(String conversationId) {
        if (conversationId != null) {
            store.remove(conversationId);
        }
    }
}
