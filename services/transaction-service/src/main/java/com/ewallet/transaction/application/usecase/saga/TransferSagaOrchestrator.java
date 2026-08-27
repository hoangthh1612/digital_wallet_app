package com.ewallet.transaction.application.usecase.saga;

import com.ewallet.transaction.application.port.in.HandleWalletEventUseCase;
import com.ewallet.transaction.application.port.out.IdempotencyPort;
import com.ewallet.transaction.domain.event.*;
import com.ewallet.transaction.domain.model.Transaction;
import com.ewallet.transaction.domain.model.TransactionId;
import com.ewallet.transaction.domain.repository.TransactionRepository;

import java.util.UUID;

/**
 * The orchestration brain of the SAGA - an Application Service that
 * drives the Transaction aggregate through its state machine in
 * reaction to wallet-service's outcomes. Although the overall pattern
 * is "choreography" (services react to each other's events rather than
 * a central engine calling them), centralizing the *decision* of what
 * happens next here keeps the state machine easy to reason about and
 * test. Each handler is one local transaction: aggregate mutation +
 * outbox event insert(s).
 */
public class TransferSagaOrchestrator implements HandleWalletEventUseCase {

    private static final String AGGREGATE_TYPE = "transaction";

    private final TransactionRepository transactionRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final IdempotencyPort idempotencyPort;

    public TransferSagaOrchestrator(TransactionRepository transactionRepository,
                                     DomainEventPublisher domainEventPublisher,
                                     IdempotencyPort idempotencyPort) {
        this.transactionRepository = transactionRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.idempotencyPort = idempotencyPort;
    }

    /** Source wallet debited successfully -> ask wallet-service to credit the destination. */
    @Override
    public void onSourceDebited(SourceDebited event) {
        if (guardDuplicate(event.transactionId(), "source-debited")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markSourceDebited();
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);

        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "CreditRequested",
                new CreditRequested(saved.getId().value(), saved.getToWalletId().value(),
                        saved.getAmount().amount(), saved.getAmount().currency()));
    }

    /** Source wallet debit rejected (e.g. insufficient funds) -> saga ends, nothing to compensate. */
    @Override
    public void onSourceDebitFailed(SourceDebitFailed event) {
        if (guardDuplicate(event.transactionId(), "source-debit-failed")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markFailed(event.reason());
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved); // raises TransactionFailed
    }

    /** Destination credited successfully -> saga completes. */
    @Override
    public void onDestinationCredited(DestinationCredited event) {
        if (guardDuplicate(event.transactionId(), "destination-credited")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markCompleted();
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved); // raises TransactionCompleted
    }

    /** Destination credit failed -> trigger the COMPENSATING transaction (refund the source wallet). */
    @Override
    public void onDestinationCreditFailed(DestinationCreditFailed event) {
        if (guardDuplicate(event.transactionId(), "destination-credit-failed")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markCompensating(event.reason());
        Transaction saved = transactionRepository.save(transaction);

        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "CompensateDebitRequested",
                new CompensateDebitRequested(saved.getId().value(), saved.getFromWalletId().value(), saved.getAmount().amount()));
    }

    /** Compensating refund confirmed -> saga ends in a (compensated) failure. */
    @Override
    public void onDebitCompensated(DebitCompensated event) {
        if (guardDuplicate(event.transactionId(), "debit-compensated")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markCompensated();
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved); // raises TransactionCompensated
    }

    @Override
    public void onTopUpCredited(TopUpCredited event) {
        if (guardDuplicate(event.transactionId(), "top-up-credited")) return;

        Transaction transaction = load(event.transactionId());
        transaction.markCompleted();
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved); // raises TransactionCompleted
    }

    @Override
    public void onTopUpCreditFailed(TopUpCreditFailed event) {
        Transaction transaction = load(event.transactionId());
        transaction.markFailed(event.reason());
        Transaction saved = transactionRepository.save(transaction);
        publishDomainEvents(saved);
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
