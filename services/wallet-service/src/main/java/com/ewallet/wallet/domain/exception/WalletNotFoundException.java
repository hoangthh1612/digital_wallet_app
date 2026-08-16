package com.ewallet.wallet.domain.exception;

import com.ewallet.wallet.domain.model.WalletId;

public class WalletNotFoundException extends RuntimeException {
    public WalletNotFoundException(WalletId id) {
        super("Wallet not found: " + id);
    }
}
