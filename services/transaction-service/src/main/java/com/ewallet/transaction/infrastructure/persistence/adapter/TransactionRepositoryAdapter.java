package com.ewallet.transaction.infrastructure.persistence.adapter;

import com.ewallet.transaction.infrastructure.persistence.entity.TransactionJpaEntity;
import com.ewallet.transaction.infrastructure.persistence.repository.TransactionJpaRepository;
import com.ewallet.transaction.domain.model.Money;
import com.ewallet.transaction.domain.model.Transaction;
import com.ewallet.transaction.domain.model.TransactionId;
import com.ewallet.transaction.domain.model.TransactionStatus;
import com.ewallet.transaction.domain.model.WalletId;
import com.ewallet.transaction.domain.repository.TransactionRepository;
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
        TransactionJpaEntity entity = toEntity(transaction);
        TransactionJpaEntity saved = jpaRepository.save(entity);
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

    private TransactionJpaEntity toEntity(Transaction t) {
        TransactionJpaEntity e = new TransactionJpaEntity();
        e.setId(t.getId().value());
        e.setFromWalletId(t.getFromWalletId().value());
        e.setToWalletId(t.getToWalletId().value());
        e.setAmount(t.getAmount().amount());
        e.setCurrency(t.getAmount().currency());
        e.setStatus(t.getStatus().name());
        e.setFailureReason(t.getFailureReason());
        return e;
    }

    private Transaction toDomain(TransactionJpaEntity e) {
        return Transaction.reconstitute(
                TransactionId.of(e.getId()),
                WalletId.of(e.getFromWalletId()),
                WalletId.of(e.getToWalletId()),
                Money.of(e.getAmount(), e.getCurrency()),
                TransactionStatus.valueOf(e.getStatus()),
                e.getFailureReason(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
