package com.example.ingestion.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * JSON payload accepted by the event-ingestion endpoint.
 *
 * @param source system that produced the event
 * @param eventType business name describing the event
 * @param payload non-empty JSON object containing event-specific data
 */
public record IngestEventRequest(
        @NotBlank(message = "source is required") String source,
        @NotBlank(message = "eventType is required") String eventType,
        @NotEmpty(message = "payload must not be empty") Map<String, Object> payload) {
}
