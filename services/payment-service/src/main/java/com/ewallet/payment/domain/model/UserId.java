package com.ewallet.payment.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object referencing a User owned by the "user" bounded context.
 * payment-service only ever holds this reference as an opaque id.
 */
public final class UserId {

    private final UUID value;

    private UserId(UUID value) {
        this.value = Objects.requireNonNull(value, "userId must not be null");
    }

    public static UserId of(UUID value) {
        return new UserId(value);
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
