package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.event.TopUpApproved;
import com.ewallet.transaction.domain.event.TopUpFailed;

public interface HandlePaymentEventUseCase {
    void onTopUpApproved(TopUpApproved event);
    void onTopUpFailed(TopUpFailed event);
}
