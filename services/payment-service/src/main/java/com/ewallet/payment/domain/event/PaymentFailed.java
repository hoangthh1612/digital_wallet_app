package com.ewallet.payment.domain.event;

import java.time.Instant;
import java.util.UUID;

/** Raised by the Payment aggregate when the external gateway declines, or wallet-service rejects the debit. */
public record PaymentFailed(UUID paymentId, String reason, Instant occurredAt) implements DomainEvent {
    public PaymentFailed(UUID paymentId, String reason) {
        this(paymentId, reason, Instant.now());
    }
}
