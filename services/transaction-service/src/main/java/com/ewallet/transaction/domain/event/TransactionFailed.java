package com.ewallet.transaction.domain.event;

import java.time.Instant;
import java.util.UUID;

public record TransactionFailed(UUID transactionId, String reason, Instant occurredAt) implements DomainEvent {
    public TransactionFailed(UUID transactionId, String reason) { this(transactionId, reason, Instant.now()); }
}
