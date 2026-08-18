package com.ewallet.transaction.domain.model;

/**
 * SAGA state machine:
 *
 *   STARTED --(SourceDebited)--> SOURCE_DEBITED --(DestinationCredited)--> COMPLETED
 *      |                              |
 *      (SourceDebitFailed)            (DestinationCreditFailed)
 *      v                              v
 *    FAILED                      COMPENSATING --(DebitCompensated)--> COMPENSATED
 */
public enum TransactionStatus {
    PENDING,
    SOURCE_DEBITED,
    COMPLETED,
    COMPENSATING,
    COMPENSATED,
    FAILED
}
