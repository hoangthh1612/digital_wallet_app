package com.ewallet.paymentgateway.domain.model;

import java.util.Objects;
import java.util.UUID;

public class WalletId {
    private final UUID value;

    private WalletId(UUID value) {
        this.value = Objects.requireNonNull(value, "walletId must not be null");
    }

    public static WalletId of(UUID value) {
        return new WalletId(value);
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof WalletId other && value.equals(other.value);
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
