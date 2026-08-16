package com.ewallet.payment.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tactical DDD building block: base class for aggregate roots (see
 * wallet-service / transaction-service for the same pattern). An
 * aggregate is the only entry point for mutating its own state, and
 * the application layer pulls raised domain events after a successful
 * save and hands them to the DomainEventPublisher (the transactional
 * outbox) - an event only becomes visible outside the aggregate if the
 * mutation actually committed.
 */
public abstract class AggregateRoot<ID> {

    private final List<Object> domainEvents = new ArrayList<>();

    protected void raise(Object domainEvent) {
        domainEvents.add(domainEvent);
    }

    /** Drains and returns the events raised since the last pull. */
    public List<Object> pullDomainEvents() {
        List<Object> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public abstract ID getId();
}
