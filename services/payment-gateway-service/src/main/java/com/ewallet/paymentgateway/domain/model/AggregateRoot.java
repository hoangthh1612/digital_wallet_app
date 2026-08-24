package com.ewallet.paymentgateway.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tactical DDD building block: base class for aggregate roots. An
 * aggregate is the only entry point for mutating the entities/value
 * objects it owns, and is the transactional consistency boundary -
 * every invariant enforced across its internal state must hold at the
 * end of every public method.
 *
 * Aggregates record significant state changes as domain events rather
 * than notifying collaborators directly. The application layer pulls
 * these events after a successful save and hands them to the
 * DomainEventPublisher (backed by the transactional outbox), so the
 * event only becomes visible to the outside world if the mutation
 * actually committed.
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
