package com.ewallet.payment.application.port.in;

import com.ewallet.payment.domain.event.WithdrawalCompensated;
import com.ewallet.payment.domain.event.WithdrawalDebitFailed;
import com.ewallet.payment.domain.event.WithdrawalDebited;

/** Inbound port: the withdrawal-SAGA reaction side of payment-service, driven by wallet-service outcomes. */
public interface HandleWalletEventUseCase {
    void onWithdrawalDebited(WithdrawalDebited event);
    void onWithdrawalDebitFailed(WithdrawalDebitFailed event);
    void onWithdrawalCompensated(WithdrawalCompensated event);
}
