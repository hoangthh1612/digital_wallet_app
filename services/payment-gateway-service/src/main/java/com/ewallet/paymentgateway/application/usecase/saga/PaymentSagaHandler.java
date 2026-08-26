package com.ewallet.paymentgateway.application.usecase.saga;

import com.ewallet.paymentgateway.application.port.in.HandleTopUpSagaUseCase;
import com.ewallet.paymentgateway.application.port.in.HandleWithdrawalSagaUseCase;
import com.ewallet.paymentgateway.application.port.out.IdempotencyPort;
import com.ewallet.paymentgateway.domain.event.*;
import com.ewallet.paymentgateway.domain.model.*;
import com.ewallet.paymentgateway.domain.repository.PaymentMethodRepository;
import com.ewallet.paymentgateway.domain.repository.PaymentOrderRepository;
import com.ewallet.paymentgateway.infrastructure.provider.PaymentProvider;
import com.ewallet.paymentgateway.infrastructure.provider.PaymentProviderFactory;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderDepositRequest;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderPaymentResult;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderWithdrawRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Xu ly cac saga integration event lien quan den nap/rut tien: nhan TopUpRequested /
 * WithdrawalRequested tu wallet-service (qua Kafka topic transaction.events), goi
 * PaymentProvider tuong ung, luu PaymentOrder va phat su kien ket qua (Completed/Failed)
 * qua transactional outbox de wallet-service cong/tru so du.
 *
 * Neu provider tra ve PENDING_OTP/PROCESSING (giao dich chua co ket qua cuoi cung ngay),
 * PaymentOrder o lai trang thai trung gian va se duoc chot boi BankWebhookHandler khi
 * bank simulator callback ket qua that su.
 *
 * Idempotent theo TopUpRequested/WithdrawalRequested.transactionId(): Kafka la at-least-once
 * nen cung 1 event co the duoc consumer nhan lai nhieu lan.
 */
public class PaymentSagaHandler implements HandleTopUpSagaUseCase, HandleWithdrawalSagaUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentSagaHandler.class);

    private final IdempotencyPort idempotencyPort;
    private final PaymentOrderRepository paymentOrderRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final PaymentProviderFactory paymentProviderFactory;
    private final DomainEventPublisher domainEventPublisher;

    public PaymentSagaHandler(IdempotencyPort idempotencyPort,
                               PaymentOrderRepository paymentOrderRepository,
                               PaymentMethodRepository paymentMethodRepository,
                               PaymentProviderFactory paymentProviderFactory,
                               DomainEventPublisher domainEventPublisher) {
        this.idempotencyPort = idempotencyPort;
        this.paymentOrderRepository = paymentOrderRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        this.paymentProviderFactory = paymentProviderFactory;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    @Transactional
    public void handleTopUpRequested(TopUpRequested event) {
        if (idempotencyPort.isDuplicate(event.transactionId())) {
            log.info("TopUpRequested {} da duoc xu ly truoc do, bo qua (idempotent)", event.transactionId());
            return;
        }

        PaymentMethod paymentMethod = loadPaymentMethod(event.paymentMethodId());
        if (paymentMethod == null) {
            log.error("Khong tim thay payment method {} cho TopUpRequested {}",
                    event.paymentMethodId(), event.transactionId());
            return;
        }

        PaymentOrder order = PaymentOrder.initiateDeposit(event.transactionId(), WalletId.of(event.walletId()),
                event.paymentMethodId(), event.amount(), event.currency(), paymentMethod.getProvider());

        PaymentProvider provider = paymentProviderFactory.getProvider(paymentMethod.getProvider());
        ProviderPaymentResult result = provider.deposit(new ProviderDepositRequest(
                event.transactionId(), event.amount(), event.currency(), paymentMethod.getLinkToken()));

        applyProviderResult(order, result);
        paymentOrderRepository.save(order);
        publishOutcomeIfTerminal(order);
        idempotencyPort.markProcessed(event.transactionId());
    }

    @Override
    @Transactional
    public void handleWithdrawalRequested(WithdrawalRequested event) {
        if (idempotencyPort.isDuplicate(event.transactionId())) {
            log.info("WithdrawalRequested {} da duoc xu ly truoc do, bo qua (idempotent)", event.transactionId());
            return;
        }

        PaymentMethod paymentMethod = loadPaymentMethod(event.paymentMethodId());
        if (paymentMethod == null) {
            log.error("Khong tim thay payment method {} cho WithdrawalRequested {}",
                    event.paymentMethodId(), event.transactionId());
            return;
        }

        PaymentOrder order = PaymentOrder.initiateWithdrawal(event.transactionId(), WalletId.of(event.walletId()),
                event.paymentMethodId(), event.amount(), event.currency(), paymentMethod.getProvider());

        PaymentProvider provider = paymentProviderFactory.getProvider(paymentMethod.getProvider());
        ProviderPaymentResult result = provider.withdraw(new ProviderWithdrawRequest(
                event.transactionId(), event.amount(), event.currency(), paymentMethod.getAccountNumber()));

        applyProviderResult(order, result);
        paymentOrderRepository.save(order);
        publishOutcomeIfTerminal(order);
        idempotencyPort.markProcessed(event.transactionId());
    }

    private PaymentMethod loadPaymentMethod(UUID paymentMethodId) {
        return paymentMethodRepository.findById(paymentMethodId.toString()).orElse(null);
    }

    private void applyProviderResult(PaymentOrder order, ProviderPaymentResult result) {
        switch (result.getStatus()) {
            case PENDING_OTP -> order.markPendingOtp(result.getExternalTransactionRef());
            case PROCESSING -> order.markProcessing(result.getExternalTransactionRef());
            case SUCCESS -> order.markCompleted(result.getExternalTransactionRef());
            case FAILED -> order.markFailed(result.getFailureReason());
        }
    }

    private void publishOutcomeIfTerminal(PaymentOrder order) {
        if (order.getStatus() == PaymentOrderStatus.COMPLETED) {
            publish(order, true);
        } else if (order.getStatus() == PaymentOrderStatus.FAILED) {
            publish(order, false);
        }
        // PENDING / PENDING_OTP / PROCESSING: chua co ket qua cuoi cung, cho BankWebhookHandler chot sau.
    }

    private void publish(PaymentOrder order, boolean success) {
        String aggregateId = order.getTransactionId().toString();
        if (order.getType() == PaymentOrderType.DEPOSIT) {
            if (success) {
                log.info("TopUpCompleted {}", order.getTransactionId());
                domainEventPublisher.publish("payment", aggregateId, "TopUpApproved",
                        new TopUpApproved(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getExternalTransactionRef()));
            } else {
                log.info("TopUpFailed {}", order.getTransactionId());
                domainEventPublisher.publish("payment", aggregateId, "TopUpFailed",
                        new TopUpFailed(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getFailureReason()));
            }
        } else {
            if (success) {
                domainEventPublisher.publish("payment", aggregateId, "WithdrawalCompleted",
                        new WithdrawalCompleted(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getExternalTransactionRef()));
            } else {
                domainEventPublisher.publish("payment", aggregateId, "WithdrawalFailed",
                        new WithdrawalFailed(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getFailureReason()));
            }
        }
    }
}
