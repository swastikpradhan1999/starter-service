package com.sugarfit.starter.context;

/**
 * Thread-local holder for request-scoped context like correlation ID.
 * Enables consistent request tracking across all layers without explicit passing.
 */
public final class RequestContext {

    private static final ThreadLocal<String> REQUEST_ID = new ThreadLocal<>();

    private RequestContext() {
        // utility class
    }

    public static void setRequestId(String requestId) {
        REQUEST_ID.set(requestId);
    }

    public static String getRequestId() {
        return REQUEST_ID.get();
    }

    public static void clear() {
        REQUEST_ID.remove();
    }
}
