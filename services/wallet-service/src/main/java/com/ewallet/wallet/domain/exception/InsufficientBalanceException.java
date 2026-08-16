package com.ewallet.wallet.domain.exception;

/** Raised by the Wallet aggregate when a debit would violate the non-negative-balance invariant. */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
