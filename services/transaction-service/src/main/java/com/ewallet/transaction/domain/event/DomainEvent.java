package com.ewallet.transaction.domain.event;

import java.time.Instant;

/**
 * Marker for events raised directly by the Transaction aggregate as it
 * moves through its own SAGA state machine. Distinct from the
 * integration events below (TransferRequested, CreditRequested, ...)
 * which the application layer (TransferSagaOrchestrator) constructs
 * explicitly to drive wallet-service - those need the full transactionId
 * correlation context, not just "this aggregate changed state".
 */
public interface DomainEvent {
    Instant occurredAt();
}
