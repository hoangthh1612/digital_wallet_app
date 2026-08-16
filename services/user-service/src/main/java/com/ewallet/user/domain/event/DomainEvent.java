package com.ewallet.user.domain.event;

import java.time.Instant;

/** Marker for events raised directly by an aggregate root as a side effect of enforcing its own invariants. */
public interface DomainEvent {
    Instant occurredAt();
}
