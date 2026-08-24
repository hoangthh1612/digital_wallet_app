package com.ewallet.paymentgateway.domain.repository;

import com.ewallet.paymentgateway.domain.model.PaymentOrder;

import java.util.Optional;
import java.util.UUID;

public interface PaymentOrderRepository {
    PaymentOrder save(PaymentOrder paymentOrder);

    Optional<PaymentOrder> findByTransactionId(UUID transactionId);
}
