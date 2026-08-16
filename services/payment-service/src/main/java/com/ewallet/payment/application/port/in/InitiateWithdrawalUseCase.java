package com.ewallet.payment.application.port.in;

import com.ewallet.payment.domain.model.Payment;
import java.math.BigDecimal;
import java.util.UUID;

/** Inbound port: initiate an external payout (withdrawal) from a wallet. */
public interface InitiateWithdrawalUseCase {
    /** Kicks off the withdrawal SAGA: persists a STARTED payment + emits WithdrawalRequested via the
     *  outbox. Funds are reserved (debited) asynchronously by wallet-service, so this returns immediately
     *  with status STARTED - clients should poll GET /{id} to observe the final outcome. */
    Payment initiateWithdrawal(UUID walletId, UUID userId, BigDecimal amount, String currency, String method, String destination);
}
