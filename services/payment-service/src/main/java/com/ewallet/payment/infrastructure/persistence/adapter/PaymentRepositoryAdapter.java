package com.ewallet.payment.infrastructure.persistence.adapter;

import com.ewallet.payment.domain.model.*;
import com.ewallet.payment.domain.repository.PaymentRepository;
import com.ewallet.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import com.ewallet.payment.infrastructure.persistence.repository.PaymentJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implements the domain-owned PaymentRepository contract on top of
 * Spring Data JPA - the only place that translates between the Payment
 * aggregate (Value Objects, state machine) and its flat relational
 * representation. The domain and application layers never see a
 * PaymentJpaEntity.
 */
@Component
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final PaymentJpaRepository jpaRepository;

    public PaymentRepositoryAdapter(PaymentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Payment save(Payment payment) {
        PaymentJpaEntity saved = jpaRepository.save(toEntity(payment));
        return toDomain(saved);
    }

    @Override
    public Optional<Payment> findById(PaymentId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Payment> findByIdForUpdate(PaymentId id) {
        return jpaRepository.findByIdForUpdate(id.value()).map(this::toDomain);
    }

    private PaymentJpaEntity toEntity(Payment p) {
        PaymentJpaEntity e = new PaymentJpaEntity();
        e.setId(p.getId().value());
        e.setWalletId(p.getWalletId().value());
        e.setUserId(p.getUserId().value());
        e.setAmount(p.getAmount().amount());
        e.setCurrency(p.getAmount().currency());
        e.setType(p.getType().name());
        e.setMethod(p.getMethod().name());
        e.setDestination(p.getDestination());
        e.setStatus(p.getStatus().name());
        e.setGatewayReference(p.getGatewayReference());
        e.setFailureReason(p.getFailureReason());
        return e;
    }

    private Payment toDomain(PaymentJpaEntity e) {
        return Payment.reconstitute(
                PaymentId.of(e.getId()),
                WalletId.of(e.getWalletId()),
                UserId.of(e.getUserId()),
                Money.of(e.getAmount(), e.getCurrency()),
                PaymentType.valueOf(e.getType()),
                PaymentMethod.valueOf(e.getMethod()),
                e.getDestination(),
                PaymentStatus.valueOf(e.getStatus()),
                e.getGatewayReference(),
                e.getFailureReason(),
                e.getCreatedAt(), e.getUpdatedAt());
    }
}
