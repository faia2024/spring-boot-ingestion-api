package com.example.ingestion;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Supplies application-wide infrastructure dependencies.
 */
@Configuration
public class AppConfig {

    /**
     * Provides UTC time to services instead of calling {@code Instant.now()} directly.
     * Injecting a clock makes timestamp-dependent unit tests deterministic.
     *
     * @return the system UTC clock used in normal application operation
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
