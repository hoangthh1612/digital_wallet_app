package com.ewallet.paymentgateway.domain.event;

import java.time.Instant;

/**
 * Marker for events raised directly by an aggregate root as a side
 * effect of enforcing its own invariants (e.g. a successful debit).
 * These are distinct from the SAGA *integration* events below
 * (TransferRequested, SourceDebited, ...): integration events carry
 * cross-service correlation data (a transactionId) that the Wallet
 * aggregate has no business knowing about, so the application layer
 * constructs and publishes those explicitly instead of the aggregate
 * raising them. Both kinds travel through the same transactional
 * outbox - a consumer simply ignores event types it doesn't recognize.
 */
public interface DomainEvent {
    Instant occurredAt();
}
