package com.ewallet.payment.domain.model;

/**
 * DEPOSIT  - money flows IN from an external payment method (card, bank
 *            transfer, e-wallet) into a wallet ("top-up via external payment").
 * WITHDRAWAL - money flows OUT of a wallet to an external destination
 *            (bank account, card) - requires reserving (debiting) the
 *            wallet funds first, so it runs as a full compensating SAGA.
 */
public enum PaymentType {
    DEPOSIT,
    WITHDRAWAL
}
