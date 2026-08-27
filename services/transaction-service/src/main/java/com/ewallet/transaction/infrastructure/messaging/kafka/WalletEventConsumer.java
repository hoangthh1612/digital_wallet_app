package com.ewallet.transaction.infrastructure.messaging.kafka;

import com.ewallet.transaction.application.port.in.HandleWalletEventUseCase;
import com.ewallet.transaction.application.port.in.HandleWithdrawalPaymentUseCase;
import com.ewallet.transaction.domain.event.*;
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
 * Listens to "wallet.events" (populated by wallet-service's outbox via
 * Debezium) and drives the transaction-service side of the SAGA state
 * machine.
 */
@Component
public class WalletEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(WalletEventConsumer.class);

    private final HandleWalletEventUseCase handleWalletEventUseCase;
    private final HandleWithdrawalPaymentUseCase handleWithdrawalPaymentUseCase;
    private final ObjectMapper objectMapper;

    public WalletEventConsumer(HandleWalletEventUseCase handleWalletEventUseCase, HandleWithdrawalPaymentUseCase handleWithdrawalPaymentUseCase, ObjectMapper objectMapper) {
        this.handleWalletEventUseCase = handleWalletEventUseCase;
        this.handleWithdrawalPaymentUseCase = handleWithdrawalPaymentUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ewallet.kafka.topic-wallet-events}", groupId = "transaction-service")
    public void onMessage(String payload,
                           @Header(value = "event_type", required = false) byte[] eventTypeHeader
//                           @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, StandardCharsets.UTF_8)
                    : inferTypeFallback(node);

            switch (eventType) {
                case "SourceDebited" -> handleWalletEventUseCase.onSourceDebited(
                        objectMapper.treeToValue(node, SourceDebited.class));
                case "SourceDebitFailed" -> handleWalletEventUseCase.onSourceDebitFailed(
                        objectMapper.treeToValue(node, SourceDebitFailed.class));
                case "DestinationCredited" -> handleWalletEventUseCase.onDestinationCredited(
                        objectMapper.treeToValue(node, DestinationCredited.class));
                case "DestinationCreditFailed" -> handleWalletEventUseCase.onDestinationCreditFailed(
                        objectMapper.treeToValue(node, DestinationCreditFailed.class));
                case "DebitCompensated" -> handleWalletEventUseCase.onDebitCompensated(
                        objectMapper.treeToValue(node, DebitCompensated.class));
                case "TopUpCredited" -> handleWalletEventUseCase.onTopUpCredited(
                        objectMapper.treeToValue(node, TopUpCredited.class)
                );
                case "TopUpCreditFailed" -> handleWalletEventUseCase.onTopUpCreditFailed(
                        objectMapper.treeToValue(node, TopUpCreditFailed.class)
                );
                case "WithdrawalDebited" -> handleWithdrawalPaymentUseCase.onWithdrawalDebited(
                        objectMapper.treeToValue(node, WithdrawalDebited.class)
                );
                case "WithdrawalDebitFailed" -> handleWithdrawalPaymentUseCase.onWithdrawalDebitFailed(
                        objectMapper.treeToValue(node, WithdrawalDebitFailed.class)
                );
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
