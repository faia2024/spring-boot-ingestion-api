package com.example.ingestion.service;

import java.util.UUID;

/**
 * Raised when a requested event is absent from the in-memory store.
 */
public class EventNotFoundException extends RuntimeException {

    /**
     * Creates a missing-event exception for the supplied identifier.
     *
     * @param id identifier that could not be found
     */
    public EventNotFoundException(UUID id) {
        super("No event exists with id %s".formatted(id));
    }
}
