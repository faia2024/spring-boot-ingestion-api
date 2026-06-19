package com.example.ingestion.model;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Immutable representation of an event accepted by this service.
 *
 * @param id server-generated identifier used to retrieve the event
 * @param source system that produced the event
 * @param eventType business name describing the event
 * @param payload event-specific JSON data
 * @param receivedAt UTC instant at which the service accepted the event
 * @param status processing status for this sample service
 */
public record EventResponse(
        UUID id,
        String source,
        String eventType,
        Map<String, Object> payload,
        Instant receivedAt,
        String status) {
}
