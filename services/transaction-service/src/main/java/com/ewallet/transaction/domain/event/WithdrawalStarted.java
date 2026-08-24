package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WithdrawalStarted(UUID transactionId, UUID walletId, UUID paymentMethodId,
                                BigDecimal amount, String currency, Instant occurredAt) {
    public WithdrawalStarted(UUID transactionId, UUID walletId, UUID paymentMethodId,
                             BigDecimal amount, String currency) {
        this(transactionId, walletId, paymentMethodId, amount, currency, Instant.now());
    }
}
