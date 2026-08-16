package com.ewallet.user.domain.model;

import java.util.ArrayList;
import java.util.List;

/** Tactical DDD building block: base class for aggregate roots (see wallet-service for full rationale). */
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
