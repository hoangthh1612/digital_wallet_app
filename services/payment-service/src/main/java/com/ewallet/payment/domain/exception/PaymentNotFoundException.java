package com.ewallet.payment.domain.exception;

import com.ewallet.payment.domain.model.PaymentId;

public class PaymentNotFoundException extends RuntimeException {
    public PaymentNotFoundException(PaymentId id) {
        super("Payment not found: " + id);
    }
}
