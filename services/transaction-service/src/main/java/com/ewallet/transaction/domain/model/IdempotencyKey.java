package com.ewallet.transaction.domain.model;

import java.util.Objects;
import java.util.UUID;

public class IdempotencyKey {
    private final String value;
    private IdempotencyKey(String value) {
        this.value = Objects.requireNonNull(value, "Idempotency Key must not be null");
    }

    public static IdempotencyKey of(String value) {
        return new IdempotencyKey(value);
    }
    public String value() { return value; }
    public static IdempotencyKey generate() {
        return new IdempotencyKey(UUID.randomUUID().toString());
    }
    @Override
    public boolean equals(Object o) {
        return o instanceof IdempotencyKey other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value; }
}
