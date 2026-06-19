package com.example.ingestion.api;

import com.example.ingestion.model.EventResponse;
import com.example.ingestion.model.IngestEventRequest;
import com.example.ingestion.service.EventService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * HTTP API for ingesting events and retrieving accepted events.
 */
@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    /**
     * Creates the controller with the service responsible for processing events.
     *
     * @param eventService event-processing service supplied by Spring
     */
    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    /**
     * Validates and accepts a new event.
     *
     * <p>The {@code @Valid} annotation ensures invalid requests are rejected before
     * they reach business logic. The response includes a Location header pointing to
     * the newly created resource.</p>
     *
     * @param request event fields supplied by the client
     * @return the accepted event with a generated identifier and receipt timestamp
     */
    @PostMapping
    public ResponseEntity<EventResponse> ingest(@Valid @RequestBody IngestEventRequest request) {
        EventResponse response = eventService.ingest(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    /**
     * Retrieves one event that was accepted during the current application lifetime.
     *
     * @param id generated identifier of the requested event
     * @return the matching event
     */
    @GetMapping("/{id}")
    public EventResponse findById(@PathVariable UUID id) {
        return eventService.findById(id);
    }
}
