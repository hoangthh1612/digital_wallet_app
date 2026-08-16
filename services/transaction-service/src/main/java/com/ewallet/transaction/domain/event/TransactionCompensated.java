package com.ewallet.transaction.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TransactionCompensated(UUID transactionId, Instant occurredAt) implements DomainEvent {
    public TransactionCompensated(UUID transactionId) { this(transactionId, Instant.now()); }
}
