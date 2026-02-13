package com.sugarfit.starter.service;

import com.sugarfit.starter.model.ExampleRequest;
import com.sugarfit.starter.model.ExampleResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ExampleService {

    private static final Logger log = LoggerFactory.getLogger(ExampleService.class);

    private final IdempotencyService idempotencyService;

    public ExampleService(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }

    /**
     * Processes the example request and returns a response with status and request ID.
     * Implements idempotency: same userId + value combination returns the same requestId.
     * Uses atomic getOrCreate to prevent race conditions.
     */
    public ExampleResponse process(ExampleRequest request) {
        String userId = request.getUserId();
        Integer value = request.getValue();

        // Check if this is a cached request (for logging purposes)
        boolean wasCached = idempotencyService.isCached(userId, value);

        // Atomically get existing or create new requestId (race-condition safe)
        String requestId = idempotencyService.getOrCreateRequestId(userId, value);

        if (wasCached) {
            log.info("Idempotent request detected for userId={}, value={}. Returning cached requestId={}",
                    userId, value, requestId);
        } else {
            log.info("Processing new request for userId={} with value={}, generated requestId={}",
                    userId, value, requestId);

            // Business logic would go here
            // Could include: validation, transformation, persistence, external calls, etc.
        }

        return ExampleResponse.builder()
                .status("SUCCESS")
                .requestId(requestId)
                .build();
    }
}
