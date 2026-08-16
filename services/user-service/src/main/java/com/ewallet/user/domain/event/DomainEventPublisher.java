package com.ewallet.user.domain.event;

/**
 * Outbound contract for publishing domain events raised by aggregates
 * in this bounded context. Unlike wallet-service/transaction-service,
 * user-service does not participate in the transfer SAGA, so it has no
 * outbox/Debezium/Kafka wiring - events raised here (UserRegistered)
 * are simply logged for now. If user-service later needs to notify
 * other services (e.g. "send a welcome email"), this is the seam where
 * a transactional-outbox-backed implementation would be swapped in,
 * without touching the domain or application layers.
 */
public interface DomainEventPublisher {
    void publish(Object domainEvent);
}
