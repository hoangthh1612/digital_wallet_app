package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.model.Transaction;

import java.math.BigDecimal;
import java.util.UUID;

public interface InitiateWithdrawalUseCase {
    public Transaction initiateWithdrawal(UUID walletId, UUID paymentMethodId, BigDecimal amount, String currency);
}
