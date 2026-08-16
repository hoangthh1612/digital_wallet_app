package com.ewallet.wallet.domain.model;

import java.util.Objects;
import java.util.UUID;

/** Value Object identifying a Wallet aggregate - never null, always valid. */
public final class WalletId {

    private final UUID value;

    private WalletId(UUID value) {
        this.value = Objects.requireNonNull(value, "walletId must not be null");
    }

    public static WalletId of(UUID value) {
        return new WalletId(value);
    }

    public static WalletId generate() {
        return new WalletId(UUID.randomUUID());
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
