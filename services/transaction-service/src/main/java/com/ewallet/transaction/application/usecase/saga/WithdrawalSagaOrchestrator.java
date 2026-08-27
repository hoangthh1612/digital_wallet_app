package com.ewallet.transaction.application.usecase.saga;

import com.ewallet.transaction.application.port.in.HandleWithdrawalPaymentUseCase;
import com.ewallet.transaction.application.port.out.IdempotencyPort;
import com.ewallet.transaction.domain.event.*;
import com.ewallet.transaction.domain.model.Transaction;
import com.ewallet.transaction.domain.model.TransactionId;
import com.ewallet.transaction.domain.repository.TransactionRepository;

import java.util.UUID;

public class WithdrawalSagaOrchestrator implements HandleWithdrawalPaymentUseCase {
    private static final String AGGREGATE_TYPE = "transaction";
    private final IdempotencyPort idempotencyPort;
    private final TransactionRepository transactionRepository;
    private final DomainEventPublisher domainEventPublisher;
    public WithdrawalSagaOrchestrator(IdempotencyPort idempotencyPort, TransactionRepository transactionRepository, DomainEventPublisher domainEventPublisher) {
        this.idempotencyPort = idempotencyPort;
        this.transactionRepository = transactionRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public void onWithdrawalCredited(WithdrawalCredited event) {
        Transaction transaction = load(event.transactionId());
        transaction.markCompleted();
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);
    }

    @Override
    public void onWithdrawalCreditFailed(WithdrawalCreditFailed event) {
        Transaction transaction = load(event.transactionId());
        transaction.markCompensating(event.reason());
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);
    }

    @Override
    public void onWithdrawalDebited(WithdrawalDebited event) {
        Transaction transaction = load(event.transactionId());
        transaction.markSourceDebited();
        Transaction saved = transactionRepository.save(transaction);
        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(),
                "WithdrawalCreditRequested", new WithdrawalCreditRequested(saved.getId().value(),
                        saved.getFromWalletId().value(), event.paymentMethodId(), saved.getAmount().amount(), saved.getAmount().currency()));

    }

    @Override
    public void onWithdrawalDebitFailed(WithdrawalDebitFailed event) {


    }
    /** Publishes whatever domain events the aggregate raised during this transition. */
    private void publishDomainEvents(Transaction transaction) {
        for (Object domainEvent : transaction.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, transaction.getId().value().toString(),
                    domainEvent.getClass().getSimpleName(), domainEvent);
        }
    }

    private Transaction load(UUID transactionId) {
        TransactionId id = TransactionId.of(transactionId);
        return transactionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalStateException("Transaction not found: " + transactionId));
    }

    private boolean guardDuplicate(UUID transactionId, String step) {
        UUID dedupKey = UUID.nameUUIDFromBytes((transactionId + ":" + step).getBytes());
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return true;
        }
        idempotencyPort.markProcessed(dedupKey);
        return false;
    }
}
