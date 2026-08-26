package com.ewallet.wallet.application.port.in;

import com.ewallet.wallet.domain.event.DepositApproved;
import com.ewallet.wallet.domain.event.TopUpCreditRequested;
import com.ewallet.wallet.domain.event.WithdrawalCompensationRequested;
import com.ewallet.wallet.domain.event.WithdrawalRequested;

/**
 * Inbound port for the payment-service SAGA participant side of
 * wallet-service - the counterpart to {@link HandleTransferSagaUseCase},
 * but reacting to external deposits/withdrawals instead of internal
 * wallet-to-wallet transfers.
 */
public interface HandlePaymentSagaUseCase {
    /** Credits the wallet for an approved external deposit. No compensation path: the gateway
     *  already took the external payer's money before this ever runs. */
    void handleDepositApproved(DepositApproved event);

    /** Attempts to reserve (debit) funds for an external withdrawal, exactly like the transfer SAGA's
     *  source-debit step - the external payout is only ever attempted by payment-service afterwards. */
    void handleWithdrawalRequested(WithdrawalRequested event);

    void handleTopUpRequested(TopUpCreditRequested event);

    /** Compensating transaction: refunds a wallet after payment-service's external payout was declined. */
    void handleWithdrawalCompensationRequested(WithdrawalCompensationRequested event);
}
