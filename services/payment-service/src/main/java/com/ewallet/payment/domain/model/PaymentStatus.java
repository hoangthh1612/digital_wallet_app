package com.ewallet.payment.domain.model;

/**
 * State machine for both payment flows:
 *
 * Deposit (no compensation needed - wallet is only ever touched after
 * the external charge is already approved):
 *   STARTED --(gateway approves)--> COMPLETED
 *   STARTED --(gateway declines)--> FAILED
 *
 * Withdrawal (funds are reserved in the wallet BEFORE the external
 * payout is attempted, so a payout failure needs a compensating refund):
 *   STARTED --(wallet debited)--> PROCESSING --(payout approved)--> COMPLETED
 *   STARTED --(wallet debit rejected)--> FAILED
 *   PROCESSING --(payout declined)--> COMPENSATING --(wallet refunded)--> COMPENSATED
 */
public enum PaymentStatus {
    STARTED,
    PROCESSING,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATED
}
