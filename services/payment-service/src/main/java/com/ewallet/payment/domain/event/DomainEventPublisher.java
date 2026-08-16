package com.ewallet.payment.domain.event;

/**
 * Outbound contract for publishing both aggregate-raised domain events
 * and application-constructed integration events. Implemented by the
 * transactional-outbox adapter - the insert MUST happen in the same
 * local transaction as the aggregate's persisted state change.
 */
public interface DomainEventPublisher {
    void publish(String aggregateType, String aggregateId, String eventType, Object payload);
}
