package com.ewallet.transaction.application.usecase;

import com.ewallet.transaction.api.dto.request.WithdrawalRequest;
import com.ewallet.transaction.application.port.in.GetTransactionUseCase;
import com.ewallet.transaction.application.port.in.InitiateTopUpUseCase;
import com.ewallet.transaction.application.port.in.InitiateTransferUseCase;
import com.ewallet.transaction.application.port.in.InitiateWithdrawalUseCase;
import com.ewallet.transaction.domain.event.DomainEventPublisher;
import com.ewallet.transaction.domain.event.TopUpRequested;
import com.ewallet.transaction.domain.event.TransferRequested;
import com.ewallet.transaction.domain.event.WithdrawalRequested;
import com.ewallet.transaction.domain.exception.TransactionNotFoundException;
import com.ewallet.transaction.domain.model.Money;
import com.ewallet.transaction.domain.model.Transaction;
import com.ewallet.transaction.domain.model.TransactionId;
import com.ewallet.transaction.domain.model.WalletId;
import com.ewallet.transaction.domain.repository.TransactionRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Application Service (DDD): SAGA initiator - "step 0" of the transfer
 * process. It is thin orchestration only: translate primitives into
 * Value Objects, let the Transaction aggregate enforce its own
 * invariants (same-wallet check, positive amount) via its factory
 * method, persist it, then publish whatever domain events the
 * aggregate raised (TransactionStarted) plus the SAGA integration
 * event (TransferRequested) that actually drives wallet-service.
 */
public class TransactionService implements InitiateTransferUseCase, GetTransactionUseCase, InitiateTopUpUseCase, InitiateWithdrawalUseCase {

    private static final String AGGREGATE_TYPE = "transaction";

    private final TransactionRepository transactionRepository;
    private final DomainEventPublisher domainEventPublisher;

    public TransactionService(TransactionRepository transactionRepository,
                               DomainEventPublisher domainEventPublisher) {
        this.transactionRepository = transactionRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Transaction initiateTransfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount, String currency) {
        if(currency.isBlank()) currency = "VND";
        Transaction transaction = Transaction.start(
                WalletId.of(fromWalletId), WalletId.of(toWalletId), Money.of(amount, currency));
        Transaction saved = transactionRepository.save(transaction);

        publishDomainEvents(saved);

        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "TransferRequested",
                new TransferRequested(saved.getId().value(), fromWalletId, toWalletId, amount, currency));

        return saved;
    }
    @Override
    public Transaction initiateTopUp(UUID walletId, UUID paymentMethodId, BigDecimal amount, String currency) {
        if(currency.isBlank()) currency = "VND";
        Transaction transaction = Transaction.initiateTopUp(WalletId.of(walletId), paymentMethodId, Money.of(amount, currency));
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);
        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "TopUpRequested",
                new TopUpRequested(saved.getId().value(), walletId, paymentMethodId, amount, currency));
        return saved;

    }
    @Override
    public Transaction initiateWithdrawal(UUID walletId, UUID paymentMethodId, BigDecimal amount, String currency) {
        if(currency.isBlank()) currency = "VND";
        Transaction transaction = Transaction.initiateWithdrawal(WalletId.of(walletId), paymentMethodId, Money.of(amount, currency));
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);
        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "WithdrawalRequested",
                new WithdrawalRequested(saved.getId().value(), walletId, paymentMethodId, amount, currency));
        return saved;
    }

    @Override
    public Transaction getById(UUID id) {
        TransactionId transactionId = TransactionId.of(id);
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));
    }

    private void publishDomainEvents(Transaction transaction) {
        for (Object event : transaction.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, transaction.getId().value().toString(),
                    event.getClass().getSimpleName(), event);
        }
    }



}
