package com.ewallet.paymentgateway.infrastructure.config;

import com.ewallet.paymentgateway.application.port.out.IdempotencyPort;
import com.ewallet.paymentgateway.application.usecase.PaymentMethodService;
import com.ewallet.paymentgateway.application.usecase.saga.PaymentSagaHandler;
import com.ewallet.paymentgateway.domain.event.DomainEventPublisher;
import com.ewallet.paymentgateway.domain.repository.PaymentMethodRepository;
import com.ewallet.paymentgateway.domain.repository.PaymentOrderRepository;
import com.ewallet.paymentgateway.infrastructure.client.BankSimulatorClient;
import com.ewallet.paymentgateway.infrastructure.idempotency.RedisIdempotencyAdapter;
import com.ewallet.paymentgateway.infrastructure.messaging.outbox.OutboxEventPublisherAdapter;
import com.ewallet.paymentgateway.infrastructure.persistence.adapter.PaymentMethodRepoAdapter;
import com.ewallet.paymentgateway.infrastructure.persistence.adapter.PaymentOrderRepoAdapter;
import com.ewallet.paymentgateway.infrastructure.persistence.repository.PaymentMethodJpaRepository;
import com.ewallet.paymentgateway.infrastructure.persistence.repository.PaymentOrderJpaRepository;
import com.ewallet.paymentgateway.infrastructure.provider.PaymentProviderFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root wiring core use cases to their Spring-managed adapters. */
@Configuration
public class BeanConfig {

    @Bean
    public PaymentMethodService paymentGatewayService(PaymentMethodRepository paymentMethodRepository,
                                                      BankSimulatorClient bankSimulatorClient) {
        return new PaymentMethodService(paymentMethodRepository);
    }

    @Bean
    public PaymentMethodRepoAdapter paymentMethodRepoAdapter(PaymentMethodJpaRepository paymentMethodJpaRepository, PaymentProviderFactory paymentProviderFactory) {
        return new PaymentMethodRepoAdapter(paymentMethodJpaRepository, paymentProviderFactory);
    }

    @Bean
    public PaymentMethodRepository paymentMethodRepository(PaymentMethodRepoAdapter paymentMethodRepoAdapter) {
        return paymentMethodRepoAdapter;
    }

    @Bean
    public PaymentOrderRepoAdapter paymentOrderRepoAdapter(PaymentOrderJpaRepository paymentOrderJpaRepository) {
        return new PaymentOrderRepoAdapter(paymentOrderJpaRepository);
    }

    @Bean
    public PaymentOrderRepository paymentOrderRepository(PaymentOrderRepoAdapter paymentOrderRepoAdapter) {
        return paymentOrderRepoAdapter;
    }

    @Bean
    public IdempotencyPort idempotencyPort(RedisIdempotencyAdapter redisIdempotencyAdapter) {
        return redisIdempotencyAdapter;
    }

    @Bean
    public DomainEventPublisher domainEventPublisher(OutboxEventPublisherAdapter outboxEventPublisherAdapter) {
        return outboxEventPublisherAdapter;
    }

    /**
     * PaymentSagaHandler implements CA HandleTopUpSagaUseCase lan HandleWithdrawalSagaUseCase -
     * dang ky 1 bean duy nhat, Spring se tu inject theo dung interface can o noi tieu thu
     * (vd TransactionEventPublisher).
     */
    @Bean
    public PaymentSagaHandler paymentSagaHandler(IdempotencyPort idempotencyPort,
                                                  PaymentOrderRepository paymentOrderRepository,
                                                  PaymentMethodRepository paymentMethodRepository,
                                                  PaymentProviderFactory paymentProviderFactory,
                                                  DomainEventPublisher domainEventPublisher) {
        return new PaymentSagaHandler(idempotencyPort, paymentOrderRepository, paymentMethodRepository,
                paymentProviderFactory, domainEventPublisher);
    }

}
