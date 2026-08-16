package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Raised by the Wallet aggregate itself whenever a debit succeeds. */
public record WalletDebited(UUID walletId, BigDecimal amount, String currency, Instant occurredAt) implements DomainEvent {
    public WalletDebited(UUID walletId, BigDecimal amount, String currency) {
        this(walletId, amount, currency, Instant.now());
    }
}
