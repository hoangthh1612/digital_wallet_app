package com.ewallet.paymentgateway.domain.exception;

import org.springframework.http.HttpStatus;

public class BankLinkNotActiveException extends PaymentException {
    public BankLinkNotActiveException(String message) {
        super(HttpStatus.CONFLICT, "BANK_LINK_NOT_ACTIVE", message);
    }
}
