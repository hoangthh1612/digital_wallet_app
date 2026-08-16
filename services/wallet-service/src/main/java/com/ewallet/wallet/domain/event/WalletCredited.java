package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Raised by the Wallet aggregate itself whenever a credit succeeds. */
public record WalletCredited(UUID walletId, BigDecimal amount, String currency, Instant occurredAt) implements DomainEvent {
    public WalletCredited(UUID walletId, BigDecimal amount, String currency) {
        this(walletId, amount, currency, Instant.now());
    }
}
