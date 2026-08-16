package com.ewallet.payment.domain.event;

import java.time.Instant;
import java.util.UUID;

/** Raised by the Payment aggregate when the external gateway approves the charge/payout. */
public record PaymentCompleted(UUID paymentId, String gatewayReference, Instant occurredAt) implements DomainEvent {
    public PaymentCompleted(UUID paymentId, String gatewayReference) {
        this(paymentId, gatewayReference, Instant.now());
    }
}
