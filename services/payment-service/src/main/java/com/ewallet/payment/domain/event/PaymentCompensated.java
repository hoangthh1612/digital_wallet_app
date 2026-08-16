package com.ewallet.payment.domain.event;

import java.time.Instant;
import java.util.UUID;

/** Raised by the Payment aggregate once the compensating wallet refund is confirmed - closes a withdrawal SAGA as compensated. */
public record PaymentCompensated(UUID paymentId, Instant occurredAt) implements DomainEvent {
    public PaymentCompensated(UUID paymentId) {
        this(paymentId, Instant.now());
    }
}
