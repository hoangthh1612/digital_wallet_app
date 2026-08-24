package com.ewallet.paymentgateway.application.port.in;

import com.ewallet.paymentgateway.domain.event.WithdrawalRequested;

public interface HandleWithdrawalSagaUseCase {
    void handleWithdrawalRequested(WithdrawalRequested event);
}
