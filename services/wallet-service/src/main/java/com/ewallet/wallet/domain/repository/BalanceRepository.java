package com.ewallet.wallet.domain.repository;

import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;

import java.util.Optional;

public interface BalanceRepository {
    /** Pessimistic lock read, used inside saga steps to serialize concurrent transfers on the same wallet. */
    Optional<B> findByIdForUpdate(WalletId id);
}
