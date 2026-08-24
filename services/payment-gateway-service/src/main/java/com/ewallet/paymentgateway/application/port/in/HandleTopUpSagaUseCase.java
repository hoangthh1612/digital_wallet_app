package com.ewallet.paymentgateway.application.port.in;

import com.ewallet.paymentgateway.domain.event.TopUpRequested;

public interface HandleTopUpSagaUseCase {
    void handleTopUpRequested(TopUpRequested event);

}
