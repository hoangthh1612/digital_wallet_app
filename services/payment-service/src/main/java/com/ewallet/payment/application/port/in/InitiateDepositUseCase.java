package com.ewallet.payment.application.port.in;

import com.ewallet.payment.domain.model.Payment;
import java.math.BigDecimal;
import java.util.UUID;

/** Inbound port: initiate an external top-up (deposit) into a wallet. */
public interface InitiateDepositUseCase {
    /** Creates the Payment, synchronously calls the external gateway, and returns the resulting state
     *  (COMPLETED or FAILED) - a deposit has no async wallet-side step until the gateway has already
     *  approved the charge, so callers see the outcome immediately rather than needing to poll. */
    Payment initiateDeposit(UUID walletId, UUID userId, BigDecimal amount, String currency, String method);
}
