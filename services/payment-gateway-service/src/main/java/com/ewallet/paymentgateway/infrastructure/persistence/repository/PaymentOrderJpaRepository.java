package com.ewallet.paymentgateway.infrastructure.persistence.repository;

import com.ewallet.paymentgateway.infrastructure.persistence.entity.PaymentOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentOrderJpaRepository extends JpaRepository<PaymentOrderEntity, UUID> {
    Optional<PaymentOrderEntity> findByTransactionId(UUID transactionId);
}
