package com.ewallet.payment.domain.event;

import java.time.Instant;

/**
 * Marker for events raised directly by the Payment aggregate as a side
 * effect of enforcing its own invariants. These are distinct from the
 * SAGA *integration* events below (WithdrawalRequested, DepositApproved,
 * ...): integration events carry cross-service correlation data that
 * the aggregate has no business knowing about, so the application layer
 * constructs and publishes those explicitly. Both kinds travel through
 * the same transactional outbox - a consumer simply ignores event types
 * it doesn't recognize.
 */
public interface DomainEvent {
    Instant occurredAt();
}
