package com.ewallet.wallet.infrastructure.persistence.repository;

import com.ewallet.wallet.infrastructure.persistence.entity.BalanceEntity;
import com.ewallet.wallet.infrastructure.persistence.entity.WalletEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface BalanceJpaRepository extends JpaRepository<BalanceEntity, UUID> {
    /** Pessimistic row lock so concurrent debit/credit on the same wallet serialize safely. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from BalanceEntity w where w.walletId = :id")
    Optional<WalletEntity> findByWalletIdForUpdate(UUID id);
}
