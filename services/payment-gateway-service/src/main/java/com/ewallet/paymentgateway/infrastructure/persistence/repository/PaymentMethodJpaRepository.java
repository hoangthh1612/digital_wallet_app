package com.ewallet.paymentgateway.infrastructure.persistence.repository;

import com.ewallet.paymentgateway.infrastructure.persistence.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodJpaRepository extends JpaRepository<PaymentMethodEntity, UUID> {
    Optional<PaymentMethodEntity> findByIdAndUserId(UUID id, UUID userId);
}
