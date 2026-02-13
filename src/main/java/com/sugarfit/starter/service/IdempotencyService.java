package com.sugarfit.starter.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for managing idempotency based on request content.
 * Uses composite key of userId + value to detect duplicate requests.
 */
@Service
public class IdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private static final int MAX_CACHE_SIZE = 10000;

    private final Map<String, String> requestIdCache = new ConcurrentHashMap<>();

    /**
     * Generates a composite cache key from userId and value.
     */
    public String generateCacheKey(String userId, Integer value) {
        return userId + ":" + value;
    }

    /**
     * Atomically retrieves existing requestId or creates and caches a new one.
     * Uses computeIfAbsent to prevent race conditions between concurrent requests.
     */
    public String getOrCreateRequestId(String userId, Integer value) {
        String cacheKey = generateCacheKey(userId, value);

        // Check size limit before potentially adding new entry
        if (requestIdCache.size() >= MAX_CACHE_SIZE) {
            log.warn("Cache size limit reached ({}). Clearing cache.", MAX_CACHE_SIZE);
            requestIdCache.clear();
        }

        return requestIdCache.computeIfAbsent(cacheKey, k -> {
            String newRequestId = UUID.randomUUID().toString();
            log.debug("Cache miss for key={}. Generated new requestId={}", cacheKey, newRequestId);
            return newRequestId;
        });
    }

    /**
     * Checks if a requestId exists for the given userId and value combination.
     * Returns true if cached, false otherwise.
     */
    public boolean isCached(String userId, Integer value) {
        String cacheKey = generateCacheKey(userId, value);
        return requestIdCache.containsKey(cacheKey);
    }

    /**
     * Returns the current cache size. Useful for monitoring/debugging.
     */
    public int getCacheSize() {
        return requestIdCache.size();
    }

    /**
     * Returns the maximum cache size limit.
     */
    public int getMaxCacheSize() {
        return MAX_CACHE_SIZE;
    }

    /**
     * Clears the cache. Useful for testing.
     */
    public void clearCache() {
        requestIdCache.clear();
        log.info("Idempotency cache cleared");
    }
}
