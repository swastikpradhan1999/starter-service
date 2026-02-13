package com.sugarfit.starter.service;

import com.sugarfit.starter.model.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class HealthService {

    @Value("${app.version:1.0.0}")
    private String appVersion;

    /**
     * Returns the current health status of the application.
     * In a production setup, this would also check downstream dependencies.
     */
    public HealthResponse getHealth() {
        return HealthResponse.builder()
                .status("UP")
                .version(appVersion)
                .timestamp(Instant.now())
                .build();
    }
}
