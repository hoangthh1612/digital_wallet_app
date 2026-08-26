package com.ewallet.transaction.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Value Object referencing a Wallet owned by the "wallet" bounded
 * context. transaction-service only ever holds this as an opaque id -
 * the actual balance/invariants live in wallet-service's own aggregate.
 */
public final class WalletId {

    private final UUID value;

    private WalletId(UUID value) {
        this.value = value == null ? UUID.fromString("00000000-0000-0000-0000-000000000000") : value;
    }

    public static WalletId of(UUID value) {
        return new WalletId(value);
    }

    public UUID value() { return value; }

    @Override
    public boolean equals(Object o) {
        return o instanceof WalletId other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value.toString(); }
}
