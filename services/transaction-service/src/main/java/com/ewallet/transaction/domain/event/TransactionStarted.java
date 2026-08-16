package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionStarted(UUID transactionId, UUID fromWalletId, UUID toWalletId,
                                  BigDecimal amount, String currency, Instant occurredAt) implements DomainEvent {
    public TransactionStarted(UUID transactionId, UUID fromWalletId, UUID toWalletId, BigDecimal amount, String currency) {
        this(transactionId, fromWalletId, toWalletId, amount, currency, Instant.now());
    }
}
