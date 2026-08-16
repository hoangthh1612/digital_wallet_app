package com.ewallet.user.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Value Object identifying a User aggregate. */
public final class UserId {

    private final UUID value;

    private UserId(UUID value) {
        this.value = Objects.requireNonNull(value, "userId must not be null");
    }

    public static UserId of(UUID value) {
        return new UserId(value);
    }

    /** The aggregate generates its own identity so its creation-time
     *  domain event (UserRegistered) can carry a valid id immediately. */
    public static UserId generate() {
        return new UserId(UUID.randomUUID());
    }

    public UUID value() { return value; }

    @Override
    public boolean equals(Object o) {
        return o instanceof UserId other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value.toString(); }
}
