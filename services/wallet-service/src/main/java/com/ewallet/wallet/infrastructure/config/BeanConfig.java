package com.ewallet.wallet.infrastructure.config;

import com.ewallet.wallet.domain.event.DomainEventPublisher;
import com.ewallet.wallet.application.port.out.IdempotencyPort;
import com.ewallet.wallet.domain.repository.WalletRepository;
import com.ewallet.wallet.application.usecase.WalletService;
import com.ewallet.wallet.application.usecase.saga.WalletSagaHandler;
import com.ewallet.wallet.application.usecase.saga.PaymentSagaHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

/** Composition root wiring core use cases to their Spring-managed adapters. */
@Configuration
public class BeanConfig {

    @Bean
    public WalletService walletService(WalletRepository walletRepository, DomainEventPublisher domainEventPublisher) {
        return new WalletService(walletRepository, domainEventPublisher);
    }

    @Bean
    public TransactionalWalletSagaHandler walletSagaHandler(WalletRepository walletRepository,
                                                            DomainEventPublisher domainEventPublisher,
                                                            IdempotencyPort idempotencyPort) {
        return new TransactionalWalletSagaHandler(walletRepository, domainEventPublisher, idempotencyPort);
    }

    @Bean
    public TransactionalPaymentSagaHandler paymentSagaHandler(WalletRepository walletRepository,
                                                              DomainEventPublisher domainEventPublisher,
                                                              IdempotencyPort idempotencyPort) {
        return new TransactionalPaymentSagaHandler(walletRepository, domainEventPublisher, idempotencyPort);
    }

    /**
     * Thin Spring-aware subclass that adds @Transactional around each saga
     * step so the wallet mutation + outbox insert + idempotency-ledger
     * insert commit or roll back together as ONE local ACID transaction -
     * the core guarantee the outbox pattern depends on.
     */
    public static class TransactionalWalletSagaHandler extends WalletSagaHandler {
        public TransactionalWalletSagaHandler(WalletRepository walletRepository,
                                              DomainEventPublisher domainEventPublisher,
                                              IdempotencyPort idempotencyPort) {
            super(walletRepository, domainEventPublisher, idempotencyPort);
        }

        @Override
        @Transactional
        public void handleTransferRequested(com.ewallet.wallet.domain.event.TransferRequested event) {
            super.handleTransferRequested(event);
        }

        @Override
        @Transactional
        public void handleCreditRequested(com.ewallet.wallet.domain.event.CreditRequested event) {
            super.handleCreditRequested(event);
        }

        @Override
        @Transactional
        public void handleCompensateDebitRequested(com.ewallet.wallet.domain.event.CompensateDebitRequested event) {
            super.handleCompensateDebitRequested(event);
        }
    }

    /**
     * Thin Spring-aware subclass that adds @Transactional around each
     * external-payment saga step, for the same atomicity reason as
     * TransactionalWalletSagaHandler above.
     */
    public static class TransactionalPaymentSagaHandler extends PaymentSagaHandler {
        public TransactionalPaymentSagaHandler(WalletRepository walletRepository,
                                               DomainEventPublisher domainEventPublisher,
                                               IdempotencyPort idempotencyPort) {
            super(walletRepository, domainEventPublisher, idempotencyPort);
        }

        @Override
        @Transactional
        public void handleDepositApproved(com.ewallet.wallet.domain.event.DepositApproved event) {
            super.handleDepositApproved(event);
        }

        @Override
        @Transactional
        public void handleWithdrawalRequested(com.ewallet.wallet.domain.event.WithdrawalRequested event) {
            super.handleWithdrawalRequested(event);
        }

        @Override
        @Transactional
        public void handleWithdrawalCompensationRequested(com.ewallet.wallet.domain.event.WithdrawalCompensationRequested event) {
            super.handleWithdrawalCompensationRequested(event);
        }

        @Override
        @Transactional
        public void handleTopUpRequested(com.ewallet.wallet.domain.event.TopUpCreditRequested event) {
            super.handleTopUpRequested(event);
        }


    }
}
