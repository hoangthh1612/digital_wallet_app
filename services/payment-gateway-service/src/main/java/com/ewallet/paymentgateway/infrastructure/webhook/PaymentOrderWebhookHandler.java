package com.ewallet.paymentgateway.infrastructure.webhook;

import com.ewallet.paymentgateway.application.port.out.IdempotencyPort;
import com.ewallet.paymentgateway.domain.event.DomainEventPublisher;
import com.ewallet.paymentgateway.domain.event.TopUpCompleted;
import com.ewallet.paymentgateway.domain.event.TopUpFailed;
import com.ewallet.paymentgateway.domain.event.WithdrawalCompleted;
import com.ewallet.paymentgateway.domain.event.WithdrawalFailed;
import com.ewallet.paymentgateway.domain.model.PaymentOrder;
import com.ewallet.paymentgateway.domain.model.PaymentOrderStatus;
import com.ewallet.paymentgateway.domain.model.PaymentOrderType;
import com.ewallet.paymentgateway.domain.repository.PaymentOrderRepository;
import com.ewallet.paymentgateway.infrastructure.client.dto.WebhookEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implementation thuc te cua BankWebhookHandler - thay the LoggingBankWebhookHandler mac dinh
 * (DefaultBankWebhookHandlerConfig se tu lui khi bean nay xuat hien trong context, nho
 * @ConditionalOnMissingBean).
 *
 * Chot trang thai cuoi cung cua PaymentOrder tuong ung khi bank simulator callback (giao dich
 * PENDING_OTP/PROCESSING luc initiate saga se duoc hoan tat o day), roi phat integration event
 * Completed/Failed de wallet-service cong/tru so du.
 *
 * Idempotent theo transactionId cua CHINH bank simulator (khong phai walletTransactionRef) vi
 * webhook co the duoc gui lai (retry toi da 3 lan) cho cung 1 su kien.
 */
@Service
public class PaymentOrderWebhookHandler implements BankWebhookHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymentOrderWebhookHandler.class);

    private final PaymentOrderRepository paymentOrderRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final IdempotencyPort idempotencyPort;

    public PaymentOrderWebhookHandler(PaymentOrderRepository paymentOrderRepository,
                                       DomainEventPublisher domainEventPublisher,
                                       IdempotencyPort idempotencyPort) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.idempotencyPort = idempotencyPort;
    }

    @Override
    @Transactional
    public void onTransactionEvent(WebhookEventPayload event) {
        UUID dedupeKey = webhookDedupeKey(event);
        if (idempotencyPort.isDuplicate(dedupeKey)) {
            log.info("Webhook bankTransactionId={} da duoc xu ly, bo qua (idempotent)", event.transactionId());
            return;
        }

        UUID transactionId = parseWalletTransactionRef(event);
        if (transactionId == null) {
            return;
        }

        PaymentOrder order = paymentOrderRepository.findByTransactionId(transactionId).orElse(null);
        if (order == null) {
            log.warn("Khong tim thay PaymentOrder cho transactionId={} (webhook bankTransactionId={})",
                    transactionId, event.transactionId());
            return;
        }

        if (order.getStatus() == PaymentOrderStatus.COMPLETED || order.getStatus() == PaymentOrderStatus.FAILED) {
            log.info("PaymentOrder {} da o trang thai cuoi ({}), bo qua webhook trung", transactionId, order.getStatus());
            idempotencyPort.markProcessed(dedupeKey);
            return;
        }

        if ("SUCCESS".equalsIgnoreCase(event.status())) {
            String ref = event.bankTransactionRef() != null ? event.bankTransactionRef() : event.transactionId();
            order.markCompleted(ref);
        } else {
            String reason = event.failureReason() != null ? event.failureReason() : "Bank simulator bao giao dich that bai";
            order.markFailed(reason);
        }

        paymentOrderRepository.save(order);
        publishOutcome(order);
        idempotencyPort.markProcessed(dedupeKey);
    }

    private UUID parseWalletTransactionRef(WebhookEventPayload event) {
        try {
            return UUID.fromString(event.walletTransactionRef());
        } catch (Exception e) {
            log.error("Webhook co walletTransactionRef khong hop le: {}", event.walletTransactionRef(), e);
            return null;
        }
    }

    private void publishOutcome(PaymentOrder order) {
        String aggregateId = order.getTransactionId().toString();
        boolean completed = order.getStatus() == PaymentOrderStatus.COMPLETED;

        if (order.getType() == PaymentOrderType.DEPOSIT) {
            if (completed) {
                domainEventPublisher.publish("PaymentOrder", aggregateId, "TopUpCompleted",
                        new TopUpCompleted(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getExternalTransactionRef()));
            } else {
                domainEventPublisher.publish("PaymentOrder", aggregateId, "TopUpFailed",
                        new TopUpFailed(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getFailureReason()));
            }
        } else {
            if (completed) {
                domainEventPublisher.publish("PaymentOrder", aggregateId, "WithdrawalCompleted",
                        new WithdrawalCompleted(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getExternalTransactionRef()));
            } else {
                domainEventPublisher.publish("PaymentOrder", aggregateId, "WithdrawalFailed",
                        new WithdrawalFailed(order.getTransactionId(), order.getWalletId().value(), order.getAmount(),
                                order.getCurrency(), order.getFailureReason()));
            }
        }
    }

    /** Namespace rieng cho khoa idempotency cua webhook (khac voi khoa transactionId dung o saga handler). */
    private UUID webhookDedupeKey(WebhookEventPayload event) {
        return UUID.nameUUIDFromBytes(("webhook:" + event.transactionId()).getBytes());
    }
}
