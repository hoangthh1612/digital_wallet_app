package com.ewallet.wallet.infrastructure.messaging.kafka;

import com.ewallet.wallet.application.port.in.HandlePaymentSagaUseCase;
import com.ewallet.wallet.domain.event.DepositApproved;
import com.ewallet.wallet.domain.event.WithdrawalCompensationRequested;
import com.ewallet.wallet.domain.event.WithdrawalRequested;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Listens to "payment.events" (populated by payment-service's outbox
 * via Debezium) and dispatches to the wallet-service side of the
 * external-payment SAGA. Mirrors {@link TransactionEventConsumer}, but
 * for payment-service's topic instead of transaction-service's.
 */
@Component
public class PaymentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final HandlePaymentSagaUseCase handlePaymentSagaUseCase;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(HandlePaymentSagaUseCase handlePaymentSagaUseCase, ObjectMapper objectMapper) {
        this.handlePaymentSagaUseCase = handlePaymentSagaUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ewallet.kafka.topic-payment-events}", groupId = "wallet-service")
    public void onMessage(String payload,
                           @Header(value = "eventType", required = false) byte[] eventTypeHeader,
                           @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, StandardCharsets.UTF_8)
                    : "UNKNOWN";

            switch (eventType) {
                case "DepositApproved" -> handlePaymentSagaUseCase.handleDepositApproved(
                        objectMapper.treeToValue(node, DepositApproved.class));
                case "WithdrawalRequested" -> handlePaymentSagaUseCase.handleWithdrawalRequested(
                        objectMapper.treeToValue(node, WithdrawalRequested.class));
                case "WithdrawalCompensationRequested" -> handlePaymentSagaUseCase.handleWithdrawalCompensationRequested(
                        objectMapper.treeToValue(node, WithdrawalCompensationRequested.class));
                default -> log.debug("Ignoring unrelated payment.events message of type '{}'", eventType);
            }
        } catch (Exception e) {
            log.error("Failed to process payment.events message: {}", payload, e);
            throw new RuntimeException(e);
        }
    }
}
