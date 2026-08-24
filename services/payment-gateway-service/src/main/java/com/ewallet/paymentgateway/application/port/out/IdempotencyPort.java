package com.ewallet.paymentgateway.application.port.out;

import java.util.UUID;

/**
 * Guards saga event handlers against duplicate delivery (Kafka's
 * at-least-once semantics + consumer retries). Redis is used as a
 * fast-path lock/cache; the infra adapter also persists a durable
 * record in the same DB transaction as the business change so the
 * guarantee holds even if Redis is flushed.
 */
public interface IdempotencyPort {
    /** @return true if this eventId has already been processed. */
    boolean isDuplicate(UUID eventId);
    void markProcessed(UUID eventId);
}
