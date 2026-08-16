package com.ewallet.transaction.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Value Object identifying a Transaction aggregate - also the SAGA correlation id. */
public final class TransactionId {

    private final UUID value;

    private TransactionId(UUID value) {
        this.value = Objects.requireNonNull(value, "transactionId must not be null");
    }

    public static TransactionId of(UUID value) {
        return new TransactionId(value);
    }

    /** Aggregates generate their own identity so domain events raised at
     *  creation time (e.g. TransactionStarted) can always carry a valid id,
     *  instead of waiting on a database-assigned one. */
    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID());
    }

    public UUID value() { return value; }

    @Override
    public boolean equals(Object o) {
        return o instanceof TransactionId other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value.toString(); }
}
