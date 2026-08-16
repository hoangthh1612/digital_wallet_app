package com.ewallet.payment.domain.repository;

import com.ewallet.payment.domain.model.Payment;
import com.ewallet.payment.domain.model.PaymentId;

import java.util.Optional;

/**
 * Repository interface for the Payment aggregate - owned by the domain
 * layer, in the aggregate's own language. Only ever loads/saves whole
 * aggregates.
 */
public interface PaymentRepository {
    Payment save(Payment payment);
    Optional<Payment> findById(PaymentId id);
    /** Pessimistic lock read, used inside saga reaction steps to serialize concurrent updates to the same payment. */
    Optional<Payment> findByIdForUpdate(PaymentId id);
}
