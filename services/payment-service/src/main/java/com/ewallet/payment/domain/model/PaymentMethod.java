package com.ewallet.payment.domain.model;

/** External rail used to move funds. Kept as a simple enum for this demo's mock gateway. */
public enum PaymentMethod {
    CARD,
    BANK_TRANSFER,
    EWALLET
}
