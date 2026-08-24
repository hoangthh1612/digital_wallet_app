package com.ewallet.paymentgateway.domain.model;

import java.util.Objects;
import java.util.UUID;

public class PaymentMethodId {
    private final UUID value;

    private PaymentMethodId(UUID value) {
        this.value = Objects.requireNonNull(value, "walletId must not be null");
    }

    public static PaymentMethodId of(UUID value) {
        return new PaymentMethodId(value);
    }

    public static PaymentMethodId generate() {
        return new PaymentMethodId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof PaymentMethodId other && value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
