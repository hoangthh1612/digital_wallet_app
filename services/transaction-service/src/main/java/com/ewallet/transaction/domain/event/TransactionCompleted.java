package com.ewallet.transaction.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TransactionCompleted(UUID transactionId, Instant occurredAt) implements DomainEvent {
    public TransactionCompleted(UUID transactionId) { this(transactionId, Instant.now()); }
}
