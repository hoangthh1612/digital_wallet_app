package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TopUpStarted(UUID transactionId, UUID walletId, UUID paymentMethodId,
                           BigDecimal amount, String currency, Instant occurredAt) {
    public TopUpStarted(UUID transactionId, UUID walletId, UUID paymentMethodId,
                        BigDecimal amount, String currency) {
        this(transactionId, walletId, paymentMethodId, amount, currency, Instant.now());
    }
}
