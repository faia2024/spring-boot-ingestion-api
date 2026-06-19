package com.example.ingestion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.ingestion.model.EventResponse;
import com.example.ingestion.model.IngestEventRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for event processing without starting a Spring application context.
 */
class EventServiceTest {

    @Test
    void ingestAssignsUtcTimestampAndStoresEvent() {
        Instant instant = Instant.parse("2026-06-19T12:00:00Z");
        EventService service = new EventService(Clock.fixed(instant, ZoneOffset.UTC));
        IngestEventRequest request = new IngestEventRequest(
                "billing-service", "invoice.created", Map.of("invoiceId", "inv_123"));

        EventResponse accepted = service.ingest(request);

        assertEquals(instant, accepted.receivedAt());
        assertEquals("accepted", accepted.status());
        assertEquals("billing-service", accepted.source());
        assertSame(accepted, service.findById(accepted.id()));
    }

    @Test
    void findByIdThrowsForUnknownEvent() {
        EventService service = new EventService(Clock.systemUTC());

        assertThrows(EventNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }
}
