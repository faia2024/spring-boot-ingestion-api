package com.example.ingestion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point for the event ingestion REST service.
 *
 * <p>{@link SpringBootApplication} enables component scanning, Spring MVC, and
 * auto-configuration for the dependencies declared in the Maven project.</p>
 */
@SpringBootApplication
public class IngestionApplication {

    /**
     * Starts the embedded HTTP server and initializes the Spring application context.
     *
     * @param args optional command-line arguments passed to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(IngestionApplication.class, args);
    }
}
