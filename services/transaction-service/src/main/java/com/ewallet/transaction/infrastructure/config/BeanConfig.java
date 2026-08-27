package com.ewallet.transaction.infrastructure.config;

import com.ewallet.transaction.application.port.out.IdempotencyPort;
import com.ewallet.transaction.application.usecase.TransactionService;
import com.ewallet.transaction.application.usecase.saga.TopUpSagaOrchestrator;
import com.ewallet.transaction.application.usecase.saga.TransferSagaOrchestrator;
import com.ewallet.transaction.application.usecase.saga.WithdrawalSagaOrchestrator;
import com.ewallet.transaction.domain.event.*;
import com.ewallet.transaction.domain.repository.TransactionRepository;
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
    @Bean
    public TransactionalPaymentSagaOrchestrator topUpSagaPaymentOrchestrator(IdempotencyPort idempotencyPort,TransactionRepository transactionRepository,
                                                                     DomainEventPublisher domainEventPublisher
                                                                     ) {
        return new TransactionalPaymentSagaOrchestrator(idempotencyPort,transactionRepository, domainEventPublisher);
    }
    @Bean
    public TransactionalPaymentWithdrawalSagaOrchestrator withdrawalSagaOrchestrator(IdempotencyPort idempotencyPort,TransactionRepository transactionRepository,
                                                                                     DomainEventPublisher domainEventPublisher) {
        return new TransactionalPaymentWithdrawalSagaOrchestrator(idempotencyPort,transactionRepository, domainEventPublisher);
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
        @Override
        @Transactional
        public com.ewallet.transaction.domain.model.Transaction initiateTopUp(
                java.util.UUID walletId, java.util.UUID paymentMethodId,
                java.math.BigDecimal amount, String currency) {
            return super.initiateTopUp(walletId, paymentMethodId, amount, currency);
        }
        @Override
        @Transactional
        public com.ewallet.transaction.domain.model.Transaction initiateWithdrawal(
                java.util.UUID walletId, java.util.UUID paymentMethodId,
                java.math.BigDecimal amount, String currency) {
            return super.initiateWithdrawal(walletId, paymentMethodId, amount, currency);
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

        @Override
        @Transactional
        public void onTopUpCredited(TopUpCredited event) { super.onTopUpCredited(event); }

        @Override
        @Transactional
        public void onTopUpCreditFailed(TopUpCreditFailed event) { super.onTopUpCreditFailed(event); }
    }
    public static class TransactionalPaymentSagaOrchestrator extends TopUpSagaOrchestrator {
        public TransactionalPaymentSagaOrchestrator(IdempotencyPort idempotencyPort,TransactionRepository transactionRepository,
                                             DomainEventPublisher domainEventPublisher
                                             ) {
            super(idempotencyPort,transactionRepository, domainEventPublisher);
        }

        @Override
        @Transactional
        public void onTopUpApproved(TopUpApproved event) { super.onTopUpApproved(event); }

        @Override
        @Transactional
        public void onTopUpFailed(TopUpFailed event) { super.onTopUpFailed(event); }

    }

    public static class TransactionalPaymentWithdrawalSagaOrchestrator extends WithdrawalSagaOrchestrator {
        public TransactionalPaymentWithdrawalSagaOrchestrator(IdempotencyPort idempotencyPort,TransactionRepository transactionRepository,
                                             DomainEventPublisher domainEventPublisher
                                             ) {
            super(idempotencyPort,transactionRepository, domainEventPublisher);
        }
        @Override
        @Transactional
        public void onWithdrawalCredited(WithdrawalCredited event) { super.onWithdrawalCredited(event); }
        @Override
        @Transactional
        public void onWithdrawalCreditFailed(WithdrawalCreditFailed event) { super.onWithdrawalCreditFailed(event); }
        @Override
        @Transactional
        public void onWithdrawalDebited(WithdrawalDebited event) { super.onWithdrawalDebited(event); }
        @Override
        @Transactional
        public void onWithdrawalDebitFailed(WithdrawalDebitFailed event) { super.onWithdrawalDebitFailed(event); }
    }
}
