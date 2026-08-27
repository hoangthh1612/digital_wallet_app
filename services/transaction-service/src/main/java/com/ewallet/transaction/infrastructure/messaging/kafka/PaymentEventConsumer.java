package com.ewallet.transaction.infrastructure.messaging.kafka;

import com.ewallet.transaction.application.port.in.HandlePaymentEventUseCase;
import com.ewallet.transaction.application.port.in.HandleWalletEventUseCase;
import com.ewallet.transaction.application.port.in.HandleWithdrawalPaymentUseCase;
import com.ewallet.transaction.domain.event.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class PaymentEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PaymentEventConsumer.class);

    private final HandleWalletEventUseCase handleWalletEventUseCase;
    private final HandlePaymentEventUseCase handlePaymentEventUseCase;
    private final HandleWithdrawalPaymentUseCase handleWithdrawalPaymentUseCase;
    private final ObjectMapper objectMapper;

    public PaymentEventConsumer(HandleWalletEventUseCase handleWalletEventUseCase, HandlePaymentEventUseCase handlePaymentEventUseCase, HandleWithdrawalPaymentUseCase handleWithdrawalPaymentUseCase, ObjectMapper objectMapper) {
        this.handleWalletEventUseCase = handleWalletEventUseCase;
        this.handlePaymentEventUseCase = handlePaymentEventUseCase;
        this.handleWithdrawalPaymentUseCase = handleWithdrawalPaymentUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ewallet.kafka.topic-payment-events}", groupId = "transaction-service")
    public void onMessage(String payload,
                          @Header(value = "event_type", required = false) byte[] eventTypeHeader
    ) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, StandardCharsets.UTF_8)
                    : inferTypeFallback(node);

            switch (eventType) {
                case "TopUpApproved" -> handlePaymentEventUseCase.onTopUpApproved(
                        objectMapper.treeToValue(node, TopUpApproved.class));
                case "TopUpFailed" -> handlePaymentEventUseCase.onTopUpFailed(
                        objectMapper.treeToValue(node, TopUpFailed.class));
                case "WithdrawalCredited" -> handleWithdrawalPaymentUseCase.onWithdrawalCredited(
                        objectMapper.treeToValue(node, WithdrawalCredited.class)
                );
                case "WithdrawalCreditFailed" -> handleWithdrawalPaymentUseCase.onWithdrawalCreditFailed(
                        objectMapper.treeToValue(node, WithdrawalCreditFailed.class)
                );
                case "DebitCompensated" -> handleWalletEventUseCase.onDebitCompensated(
                        objectMapper.treeToValue(node, DebitCompensated.class));
                default -> log.warn("Unrecognized wallet event type '{}', skipping: {}", eventType, payload);
            }
        } catch (Exception e) {
            log.error("Failed to process wallet.events message: {}", payload, e);
            throw new RuntimeException(e);
        }
    }

    private String inferTypeFallback(JsonNode node) {
        if (node.has("reason") && node.has("toWalletId")) return "DestinationCreditFailed";
        if (node.has("reason") && node.has("fromWalletId")) return "SourceDebitFailed";
        if (node.has("toWalletId")) return "DestinationCredited";
        if (node.has("amount") && node.has("fromWalletId")) return "SourceDebited";
        if (node.has("fromWalletId")) return "DebitCompensated";
        return "UNKNOWN";
    }
}
