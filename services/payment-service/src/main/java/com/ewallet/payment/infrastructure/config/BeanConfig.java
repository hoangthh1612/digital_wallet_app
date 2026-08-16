package com.ewallet.payment.infrastructure.config;

import com.ewallet.payment.application.port.out.IdempotencyPort;
import com.ewallet.payment.application.port.out.PaymentGatewayPort;
import com.ewallet.payment.application.usecase.PaymentService;
import com.ewallet.payment.application.usecase.saga.PaymentSagaHandler;
import com.ewallet.payment.domain.event.DomainEventPublisher;
import com.ewallet.payment.domain.event.WithdrawalCompensated;
import com.ewallet.payment.domain.event.WithdrawalDebitFailed;
import com.ewallet.payment.domain.event.WithdrawalDebited;
import com.ewallet.payment.domain.repository.PaymentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/** Composition root wiring core use cases to their Spring-managed adapters. */
@Configuration
public class BeanConfig {

    @Bean
    public TransactionalPaymentService paymentService(PaymentRepository paymentRepository,
                                                        DomainEventPublisher domainEventPublisher,
                                                        PaymentGatewayPort paymentGatewayPort) {
        return new TransactionalPaymentService(paymentRepository, domainEventPublisher, paymentGatewayPort);
    }

    @Bean
    public TransactionalPaymentSagaHandler paymentSagaHandler(PaymentRepository paymentRepository,
                                                                DomainEventPublisher domainEventPublisher,
                                                                IdempotencyPort idempotencyPort,
                                                                PaymentGatewayPort paymentGatewayPort) {
        return new TransactionalPaymentSagaHandler(paymentRepository, domainEventPublisher, idempotencyPort, paymentGatewayPort);
    }

    /**
     * Thin Spring-aware subclass adding @Transactional so "create/mutate
     * payment row" + "outbox insert" commit atomically - deposit also
     * wraps the synchronous gateway call, which is safe here because the
     * mock gateway never itself touches the database.
     */
    public static class TransactionalPaymentService extends PaymentService {
        public TransactionalPaymentService(PaymentRepository paymentRepository,
                                            DomainEventPublisher domainEventPublisher,
                                            PaymentGatewayPort paymentGatewayPort) {
            super(paymentRepository, domainEventPublisher, paymentGatewayPort);
        }

        @Override
        @Transactional
        public com.ewallet.payment.domain.model.Payment initiateDeposit(
                UUID walletId, UUID userId, BigDecimal amount, String currency, String method) {
            return super.initiateDeposit(walletId, userId, amount, currency, method);
        }

        @Override
        @Transactional
        public com.ewallet.payment.domain.model.Payment initiateWithdrawal(
                UUID walletId, UUID userId, BigDecimal amount, String currency, String method, String destination) {
            return super.initiateWithdrawal(walletId, userId, amount, currency, method, destination);
        }
    }

    /** Adds @Transactional around every SAGA reaction step for the same atomicity reason. */
    public static class TransactionalPaymentSagaHandler extends PaymentSagaHandler {
        public TransactionalPaymentSagaHandler(PaymentRepository paymentRepository,
                                                DomainEventPublisher domainEventPublisher,
                                                IdempotencyPort idempotencyPort,
                                                PaymentGatewayPort paymentGatewayPort) {
            super(paymentRepository, domainEventPublisher, idempotencyPort, paymentGatewayPort);
        }

        @Override
        @Transactional
        public void onWithdrawalDebited(WithdrawalDebited event) { super.onWithdrawalDebited(event); }

        @Override
        @Transactional
        public void onWithdrawalDebitFailed(WithdrawalDebitFailed event) { super.onWithdrawalDebitFailed(event); }

        @Override
        @Transactional
        public void onWithdrawalCompensated(WithdrawalCompensated event) { super.onWithdrawalCompensated(event); }
    }
}
