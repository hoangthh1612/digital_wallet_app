package com.ewallet.transaction.infrastructure.config;

import com.ewallet.transaction.domain.event.CompensateDebitRequested;
import com.ewallet.transaction.domain.event.CreditRequested;
import com.ewallet.transaction.domain.event.DebitCompensated;
import com.ewallet.transaction.domain.event.DestinationCredited;
import com.ewallet.transaction.domain.event.DestinationCreditFailed;
import com.ewallet.transaction.domain.event.SourceDebited;
import com.ewallet.transaction.domain.event.SourceDebitFailed;
import com.ewallet.transaction.domain.event.DomainEventPublisher;
import com.ewallet.transaction.application.port.out.IdempotencyPort;
import com.ewallet.transaction.domain.repository.TransactionRepository;
import com.ewallet.transaction.application.usecase.TransactionService;
import com.ewallet.transaction.application.usecase.saga.TransferSagaOrchestrator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

/** Composition root wiring the framework-agnostic core use cases to Spring-managed adapters. */
@Configuration
public class BeanConfig {

    @Bean
    public TransactionalTransactionService transactionService(TransactionRepository transactionRepository,
                                                                DomainEventPublisher domainEventPublisher) {
        return new TransactionalTransactionService(transactionRepository, domainEventPublisher);
    }

    @Bean
    public TransactionalSagaOrchestrator transferSagaOrchestrator(TransactionRepository transactionRepository,
                                                                    DomainEventPublisher domainEventPublisher,
                                                                    IdempotencyPort idempotencyPort) {
        return new TransactionalSagaOrchestrator(transactionRepository, domainEventPublisher, idempotencyPort);
    }

    /** Adds @Transactional so "create transaction row" + "insert outbox row" commit atomically. */
    public static class TransactionalTransactionService extends TransactionService {
        public TransactionalTransactionService(TransactionRepository transactionRepository,
                                                 DomainEventPublisher domainEventPublisher) {
            super(transactionRepository, domainEventPublisher);
        }

        @Override
        @Transactional
        public com.ewallet.transaction.domain.model.Transaction initiateTransfer(
                java.util.UUID fromWalletId, java.util.UUID toWalletId,
                java.math.BigDecimal amount, String currency) {
            return super.initiateTransfer(fromWalletId, toWalletId, amount, currency);
        }
    }

    /** Adds @Transactional around every SAGA reaction step for the same atomicity reason. */
    public static class TransactionalSagaOrchestrator extends TransferSagaOrchestrator {
        public TransactionalSagaOrchestrator(TransactionRepository transactionRepository,
                                              DomainEventPublisher domainEventPublisher,
                                              IdempotencyPort idempotencyPort) {
            super(transactionRepository, domainEventPublisher, idempotencyPort);
        }

        @Override
        @Transactional
        public void onSourceDebited(SourceDebited event) { super.onSourceDebited(event); }

        @Override
        @Transactional
        public void onSourceDebitFailed(SourceDebitFailed event) { super.onSourceDebitFailed(event); }

        @Override
        @Transactional
        public void onDestinationCredited(DestinationCredited event) { super.onDestinationCredited(event); }

        @Override
        @Transactional
        public void onDestinationCreditFailed(DestinationCreditFailed event) { super.onDestinationCreditFailed(event); }

        @Override
        @Transactional
        public void onDebitCompensated(DebitCompensated event) { super.onDebitCompensated(event); }
    }
}
