package com.ewallet.transaction.domain.exception;

import com.ewallet.transaction.domain.model.TransactionId;

public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(TransactionId id) {
        super("Transaction not found: " + id);
    }
}
