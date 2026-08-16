package com.ewallet.payment.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Value Object identifying a Payment aggregate - also the payment SAGA correlation id. */
public final class PaymentId {

    private final UUID value;

    private PaymentId(UUID value) {
        this.value = Objects.requireNonNull(value, "paymentId must not be null");
    }

    public static PaymentId of(UUID value) {
        return new PaymentId(value);
    }

    /** Aggregates generate their own identity so creation-time domain events
     *  (e.g. PaymentInitiated) can always carry a valid id immediately. */
    public static PaymentId generate() {
        return new PaymentId(UUID.randomUUID());
    }

    public UUID value() { return value; }

    @Override
    public boolean equals(Object o) {
        return o instanceof PaymentId other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value.toString(); }
}
