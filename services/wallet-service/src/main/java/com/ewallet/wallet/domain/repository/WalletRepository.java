package com.ewallet.wallet.domain.repository;

import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;

import java.util.Optional;

/**
 * Repository interface for the Wallet aggregate - owned by the domain
 * layer (Evans' Repository pattern: the domain defines the contract in
 * its own ubiquitous language, infrastructure supplies the JPA-backed
 * implementation). Only ever loads/saves whole aggregates, never
 * exposes partial/internal state.
 */
public interface WalletRepository {
    Wallet save(Wallet wallet);
    Optional<Wallet> findById(WalletId id);
    /** Pessimistic lock read, used inside saga steps to serialize concurrent transfers on the same wallet. */
    Optional<Wallet> findByIdForUpdate(WalletId id);
}
