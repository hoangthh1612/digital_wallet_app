package com.ewallet.transaction.domain.repository;

import com.ewallet.transaction.domain.model.Transaction;
import com.ewallet.transaction.domain.model.TransactionId;

import java.util.Optional;

/** Repository interface for the Transaction aggregate - owned by the domain layer. */
public interface TransactionRepository {
    Transaction save(Transaction transaction);
    Optional<Transaction> findById(TransactionId id);
    Optional<Transaction> findByIdForUpdate(TransactionId id);
}
