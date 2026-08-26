package com.ewallet.transaction.infrastructure.persistence.adapter;

import com.ewallet.transaction.domain.model.*;
import com.ewallet.transaction.domain.repository.TransactionRepository;
import com.ewallet.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.ewallet.transaction.infrastructure.persistence.repository.TransactionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implements the domain-owned TransactionRepository contract on top of
 * Spring Data JPA - the only place that translates between the
 * Transaction aggregate (Value Objects, state machine) and its flat
 * relational representation.
 */
@Component
public class TransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;

    public TransactionRepositoryAdapter(TransactionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = toEntity(transaction);
        TransactionEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Transaction> findById(TransactionId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Transaction> findByIdForUpdate(TransactionId id) {
        return jpaRepository.findByIdForUpdate(id.value()).map(this::toDomain);
    }

    private TransactionEntity toEntity(Transaction t) {
        TransactionEntity e = new TransactionEntity();
        e.setId(t.getId().value());
        e.setFromWalletId(t.getFromWalletId() == null ? null : t.getFromWalletId().value());
        e.setToWalletId(t.getToWalletId() == null ? null : t.getToWalletId().value());
        e.setAmount(t.getAmount().amount());
        e.setCurrency(t.getAmount().currency());
        e.setStatus(t.getStatus().name());
        e.setType(t.getType().name());
        e.setFailureReason(t.getFailureReason());
        e.setIdempotencyKey(t.getIdempotencyKey());
        e.setCreatedAt(t.getCreatedAt());
//        e.setUpdatedAt(t.getUpdatedAt());
        return e;
    }

    private Transaction toDomain(TransactionEntity e) {
        return Transaction.reconstitute(
                TransactionId.of(e.getId()),
                WalletId.of(e.getFromWalletId()),
                WalletId.of(e.getToWalletId()),
                Money.of(e.getAmount(), e.getCurrency()),
                TransactionStatus.valueOf(e.getStatus()),
                TransactionType.valueOf(e.getType()),
                e.getIdempotencyKey(),
                e.getFailureReason(), e.getCreatedAt(), e.getUpdatedAt());

    }
}
