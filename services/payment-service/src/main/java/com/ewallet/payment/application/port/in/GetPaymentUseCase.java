package com.ewallet.payment.application.port.in;

import com.ewallet.payment.domain.model.Payment;
import java.util.UUID;

public interface GetPaymentUseCase {
    Payment getById(UUID id);
}
