package com.ewallet.paymentgateway.infrastructure.persistence.adapter;

import com.ewallet.paymentgateway.domain.model.PaymentOrder;
import com.ewallet.paymentgateway.domain.model.PaymentOrderStatus;
import com.ewallet.paymentgateway.domain.model.PaymentOrderType;
import com.ewallet.paymentgateway.domain.model.WalletId;
import com.ewallet.paymentgateway.domain.repository.PaymentOrderRepository;
import com.ewallet.paymentgateway.infrastructure.persistence.entity.PaymentMethodEntity;
import com.ewallet.paymentgateway.infrastructure.persistence.entity.PaymentOrderEntity;
import com.ewallet.paymentgateway.infrastructure.persistence.repository.PaymentOrderJpaRepository;

import java.util.Optional;
import java.util.UUID;

public class PaymentOrderRepoAdapter implements PaymentOrderRepository {

    private final PaymentOrderJpaRepository jpaRepository;

    public PaymentOrderRepoAdapter(PaymentOrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PaymentOrder save(PaymentOrder paymentOrder) {
        // Upsert theo transactionId: cung 1 aggregate co the duoc save() nhieu lan trong vong doi
        // (PENDING -> PENDING_OTP -> COMPLETED), moi lan phai cap nhat cung 1 ban ghi, khong insert moi.
        PaymentOrderEntity entity = jpaRepository.findByTransactionId(paymentOrder.getTransactionId())
                .orElseGet(PaymentOrderEntity::new);
        applyToEntity(paymentOrder, entity);
        PaymentOrderEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PaymentOrder> findByTransactionId(UUID transactionId) {
        return jpaRepository.findByTransactionId(transactionId).map(this::toDomain);
    }

    private void applyToEntity(PaymentOrder domain, PaymentOrderEntity entity) {
        entity.setTransactionId(domain.getTransactionId());
        entity.setWalletId(domain.getWalletId().value());
        entity.setType(domain.getType().name());
        entity.setAmount(domain.getAmount());
        if (domain.getCurrency() != null) {
            entity.setCurrency(domain.getCurrency());
        }
        entity.setStatus(domain.getStatus().name());
        entity.setProvider(domain.getProvider());
        if (domain.getPaymentMethodId() != null) {
            // Chi can id lam FK reference - khong load lai toan bo PaymentMethodEntity tu DB.
            entity.setPaymentMethod(PaymentMethodEntity.builder().id(domain.getPaymentMethodId()).build());
        }
        entity.setExternalTransactionRef(domain.getExternalTransactionRef());
        entity.setFailureReason(domain.getFailureReason());
        entity.setCompletedAt(domain.getCompletedAt());
    }

    private PaymentOrder toDomain(PaymentOrderEntity entity) {
        UUID paymentMethodId = entity.getPaymentMethod() != null ? entity.getPaymentMethod().getId() : null;
        return PaymentOrder.restore(
                entity.getId(),
                entity.getTransactionId(),
                WalletId.of(entity.getWalletId()),
                paymentMethodId,
                PaymentOrderType.valueOf(entity.getType()),
                entity.getAmount(),
                entity.getCurrency(),
                PaymentOrderStatus.valueOf(entity.getStatus()),
                entity.getProvider(),
                entity.getExternalTransactionRef(),
                entity.getFailureReason(),
                entity.getCompletedAt()
        );
    }
}
