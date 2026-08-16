package com.ewallet.transaction.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Tactical DDD building block: base class for aggregate roots. See
 * wallet-service's AggregateRoot for the full rationale - the short
 * version: an aggregate enforces its own invariants and records
 * significant state changes as domain events instead of calling out to
 * collaborators directly; the application layer pulls and publishes
 * those events only after a successful commit.
 */
public abstract class AggregateRoot<ID> {

    private final List<Object> domainEvents = new ArrayList<>();

    protected void raise(Object domainEvent) {
        domainEvents.add(domainEvent);
    }

    public List<Object> pullDomainEvents() {
        List<Object> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }

    public abstract ID getId();
}
