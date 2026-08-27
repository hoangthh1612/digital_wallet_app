package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.event.WithdrawalCreditFailed;
import com.ewallet.transaction.domain.event.WithdrawalCredited;
import com.ewallet.transaction.domain.event.WithdrawalDebitFailed;
import com.ewallet.transaction.domain.event.WithdrawalDebited;

public interface HandleWithdrawalPaymentUseCase {
    void onWithdrawalCredited(WithdrawalCredited event);
    void onWithdrawalCreditFailed(WithdrawalCreditFailed event);
    void onWithdrawalDebited(WithdrawalDebited event);
    void onWithdrawalDebitFailed(WithdrawalDebitFailed event);
}
