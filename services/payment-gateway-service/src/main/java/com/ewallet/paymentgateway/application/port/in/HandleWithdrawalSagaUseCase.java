package com.ewallet.paymentgateway.application.port.in;

import com.ewallet.paymentgateway.domain.event.WithdrawalCreditRequested;

public interface HandleWithdrawalSagaUseCase {
    void handleWithdrawalCreditRequested(WithdrawalCreditRequested event);
}
