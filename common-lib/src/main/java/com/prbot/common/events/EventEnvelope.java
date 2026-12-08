package com.prbot.common.events;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        String correlationId,
        String eventType,
        Instant timestamp,
        T payload) {

    public static <T> EventEnvelope<T> of(String correlationId, String eventType, T payload) {
        return new EventEnvelope<>(UUID.randomUUID(), correlationId, eventType, Instant.now(), payload);
    }
}