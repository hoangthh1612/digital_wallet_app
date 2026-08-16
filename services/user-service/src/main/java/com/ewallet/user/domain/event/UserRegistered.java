package com.ewallet.user.domain.event;

import java.time.Instant;
import java.util.UUID;

/** Raised by the User aggregate itself the moment a new user is registered. */
public record UserRegistered(UUID userId, String email, Instant occurredAt) implements DomainEvent {
    public UserRegistered(UUID userId, String email) {
        this(userId, email, Instant.now());
    }
}
