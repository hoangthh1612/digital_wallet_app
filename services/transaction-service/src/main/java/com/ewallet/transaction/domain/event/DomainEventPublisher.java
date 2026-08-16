package com.ewallet.transaction.domain.event;

/**
 * Outbound contract for publishing both aggregate-raised domain events
 * and application-constructed integration events, backed by the
 * transactional outbox (see adapter/out/messaging/outbox).
 */
public interface DomainEventPublisher {
    void publish(String aggregateType, String aggregateId, String eventType, Object payload);
}
