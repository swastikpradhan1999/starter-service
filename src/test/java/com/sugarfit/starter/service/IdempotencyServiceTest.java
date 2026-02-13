package com.sugarfit.starter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class IdempotencyServiceTest {

    private IdempotencyService idempotencyService;

    @BeforeEach
    void setUp() {
        idempotencyService = new IdempotencyService();
    }

    @Test
    void generateCacheKey_createsCompositeKey() {
        String key = idempotencyService.generateCacheKey("user123", 42);

        assertThat(key).isEqualTo("user123:42");
    }

    @Test
    void getOrCreateRequestId_generatesNewIdOnFirstCall() {
        String requestId = idempotencyService.getOrCreateRequestId("user123", 42);

        assertThat(requestId).isNotNull();
        assertThat(requestId).isNotEmpty();
    }

    @Test
    void getOrCreateRequestId_returnsSameIdOnSubsequentCalls() {
        String requestId1 = idempotencyService.getOrCreateRequestId("user123", 42);
        String requestId2 = idempotencyService.getOrCreateRequestId("user123", 42);
        String requestId3 = idempotencyService.getOrCreateRequestId("user123", 42);

        assertThat(requestId1).isEqualTo(requestId2).isEqualTo(requestId3);
    }

    @Test
    void getOrCreateRequestId_returnsDifferentIdsForDifferentKeys() {
        String requestId1 = idempotencyService.getOrCreateRequestId("user1", 10);
        String requestId2 = idempotencyService.getOrCreateRequestId("user2", 20);

        assertThat(requestId1).isNotEqualTo(requestId2);
    }

    @Test
    void getOrCreateRequestId_returnsDifferentIdForSameUserDifferentValue() {
        String requestId1 = idempotencyService.getOrCreateRequestId("user1", 10);
        String requestId2 = idempotencyService.getOrCreateRequestId("user1", 20);

        assertThat(requestId1).isNotEqualTo(requestId2);
    }

    @Test
    void getOrCreateRequestId_returnsDifferentIdForDifferentUserSameValue() {
        String requestId1 = idempotencyService.getOrCreateRequestId("user1", 10);
        String requestId2 = idempotencyService.getOrCreateRequestId("user2", 10);

        assertThat(requestId1).isNotEqualTo(requestId2);
    }

    @Test
    void isCached_returnsFalseWhenNotCached() {
        boolean result = idempotencyService.isCached("user123", 42);

        assertThat(result).isFalse();
    }

    @Test
    void isCached_returnsTrueAfterGetOrCreate() {
        idempotencyService.getOrCreateRequestId("user123", 42);

        boolean result = idempotencyService.isCached("user123", 42);

        assertThat(result).isTrue();
    }

    @Test
    void getCacheSize_returnsCorrectCount() {
        assertThat(idempotencyService.getCacheSize()).isEqualTo(0);

        idempotencyService.getOrCreateRequestId("user1", 10);
        assertThat(idempotencyService.getCacheSize()).isEqualTo(1);

        idempotencyService.getOrCreateRequestId("user2", 20);
        assertThat(idempotencyService.getCacheSize()).isEqualTo(2);

        // Same key shouldn't increase size
        idempotencyService.getOrCreateRequestId("user1", 10);
        assertThat(idempotencyService.getCacheSize()).isEqualTo(2);
    }

    @Test
    void clearCache_removesAllEntries() {
        idempotencyService.getOrCreateRequestId("user1", 10);
        idempotencyService.getOrCreateRequestId("user2", 20);

        idempotencyService.clearCache();

        assertThat(idempotencyService.getCacheSize()).isEqualTo(0);
        assertThat(idempotencyService.isCached("user1", 10)).isFalse();
    }

    @Test
    void getMaxCacheSize_returnsConfiguredLimit() {
        assertThat(idempotencyService.getMaxCacheSize()).isEqualTo(10000);
    }
}
