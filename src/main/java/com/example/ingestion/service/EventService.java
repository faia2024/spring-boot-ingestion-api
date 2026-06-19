package com.example.ingestion.service;

import com.example.ingestion.model.EventResponse;
import com.example.ingestion.model.IngestEventRequest;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Performs the small amount of processing required to accept and retrieve events.
 *
 * <p>This sample deliberately stores events in memory. It is thread-safe for one
 * running instance, but its contents disappear when that instance restarts.</p>
 */
@Service
public class EventService {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventService.class);

    private final Clock clock;
    private final Map<UUID, EventResponse> events = new ConcurrentHashMap<>();

    /**
     * Creates the service with a clock supplied by application configuration.
     *
     * @param clock UTC clock used for event receipt timestamps
     */
    public EventService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Assigns metadata to an event and stores it for retrieval during this process lifetime.
     *
     * @param request already-validated incoming event
     * @return immutable representation of the accepted event
     */
    public EventResponse ingest(IngestEventRequest request) {
        UUID id = UUID.randomUUID();
        Instant receivedAt = Instant.now(clock);
        EventResponse response = new EventResponse(
                id,
                request.source(),
                request.eventType(),
                request.payload(),
                receivedAt,
                "accepted");

        // ConcurrentHashMap allows simultaneous HTTP requests without corrupting storage.
        events.put(id, response);
        // Log metadata only; application payloads may contain sensitive customer data.
        LOGGER.info("Accepted event id={} source={} type={}", id, request.source(), request.eventType());
        return response;
    }

    /**
     * Finds an event by ID or reports that it was not accepted by this running instance.
     *
     * @param id identifier of the event to retrieve
     * @return the stored event
     * @throws EventNotFoundException when the event is absent
     */
    public EventResponse findById(UUID id) {
        EventResponse event = events.get(id);
        if (event == null) {
            throw new EventNotFoundException(id);
        }
        return event;
    }
}
