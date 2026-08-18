package com.ewallet.wallet.infrastructure.persistence.adapter;

import com.ewallet.wallet.infrastructure.persistence.entity.WalletEntity;
import com.ewallet.wallet.infrastructure.persistence.entity.WalletEntity;
import com.ewallet.wallet.infrastructure.persistence.repository.WalletJpaRepository;
import com.ewallet.wallet.infrastructure.redis.WalletBalanceCache;
import com.ewallet.wallet.domain.model.Money;
import com.ewallet.wallet.domain.model.UserId;
import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;
import com.ewallet.wallet.domain.model.WalletStatus;
import com.ewallet.wallet.domain.repository.WalletRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Optional;

/**
 * Implements the domain-owned WalletRepository contract on top of
 * Spring Data JPA, and is the ONLY place that translates between the
 * Wallet aggregate (Value Objects, invariants) and its flat relational
 * representation (WalletJpaEntity). The domain and application layers
 * never see a WalletJpaEntity.
 */
@Component
public class WalletRepositoryAdapter implements WalletRepository {

    private final WalletJpaRepository jpaRepository;
    private final WalletBalanceCache walletBalanceCache;

    public WalletRepositoryAdapter(WalletJpaRepository jpaRepository, WalletBalanceCache walletBalanceCache) {
        this.jpaRepository = jpaRepository;
        this.walletBalanceCache = walletBalanceCache;
    }

    @Override
    public Wallet save(Wallet wallet) {
        WalletEntity entity = toEntity(wallet);
        WalletEntity saved = jpaRepository.save(entity);

        // Only refresh the cache AFTER the enclosing transaction actually
        // commits - otherwise a rollback (e.g. insufficient balance check
        // failing further down the saga step) would leave a stale/incorrect
        // value in Redis.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    walletBalanceCache.put(saved.getId(), saved.getAvailableBalance());
                }
            });
        } else {
            walletBalanceCache.put(saved.getId(), saved.getAvailableBalance());
        }

        return toDomain(saved);
    }

    @Override
    public Optional<Wallet> findById(WalletId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(WalletId id) {
        return jpaRepository.findByIdForUpdate(id.value()).map(this::toDomain);
    }

    private WalletEntity toEntity(Wallet w) {
        WalletEntity e = new WalletEntity();
        e.setId(w.getId().value());
        e.setUserId(w.getUserId().value());
        e.setCurrency(w.getBalance().currency());
        e.setAvailableBalance(w.getBalance().amount());
        e.setStatus(w.getStatus() != null ? w.getStatus().name() : WalletStatus.ACTIVE.name());
        e.setVersion(w.getVersion());
        return e;
    }

    private Wallet toDomain(WalletEntity e) {
        return Wallet.reconstitute(
                WalletId.of(e.getId()),
                UserId.of(e.getUserId()),
                Money.of(e.getAvailableBalance(), e.getCurrency()),
                WalletStatus.valueOf(e.getStatus()),
                e.getVersion(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
