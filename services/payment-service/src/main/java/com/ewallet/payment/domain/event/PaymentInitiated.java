package com.ewallet.payment.domain.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Raised by the Payment aggregate itself when a deposit or withdrawal is opened. */
public record PaymentInitiated(UUID paymentId, UUID walletId, UUID userId, BigDecimal amount,
                                String currency, String type, Instant occurredAt) implements DomainEvent {
    public PaymentInitiated(UUID paymentId, UUID walletId, UUID userId, BigDecimal amount, String currency, String type) {
        this(paymentId, walletId, userId, amount, currency, type, Instant.now());
    }
}
