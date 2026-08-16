package com.ewallet.payment.infrastructure.messaging.kafka;

import com.ewallet.payment.application.port.in.HandleWalletEventUseCase;
import com.ewallet.payment.domain.event.WithdrawalCompensated;
import com.ewallet.payment.domain.event.WithdrawalDebitFailed;
import com.ewallet.payment.domain.event.WithdrawalDebited;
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
 * Debezium) for the withdrawal-SAGA outcomes only - deposit is a
 * one-way flow (payment-service -> wallet-service) with nothing to
 * react to here. The Kafka header "eventType" (set by Debezium's
 * EventRouter SMT) tells us which withdrawal-saga step this is; any
 * other event type on this topic (e.g. the transfer SAGA's
 * SourceDebited/DestinationCredited) is simply ignored.
 */
@Component
public class WalletEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(WalletEventConsumer.class);

    private final HandleWalletEventUseCase handleWalletEventUseCase;
    private final ObjectMapper objectMapper;

    public WalletEventConsumer(HandleWalletEventUseCase handleWalletEventUseCase, ObjectMapper objectMapper) {
        this.handleWalletEventUseCase = handleWalletEventUseCase;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ewallet.kafka.topic-wallet-events}", groupId = "payment-service")
    public void onMessage(String payload,
                           @Header(value = "eventType", required = false) byte[] eventTypeHeader,
                           @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, StandardCharsets.UTF_8)
                    : "UNKNOWN";

            // Only the withdrawal-SAGA events carry a "paymentId" field - the
            // transfer SAGA's wallet events (SourceDebited, WalletDebited, ...)
            // don't, so they fall straight through to the default/no-op case.
            if (!node.has("paymentId")) {
                return;
            }

            switch (eventType) {
                case "WithdrawalDebited" -> handleWalletEventUseCase.onWithdrawalDebited(
                        objectMapper.treeToValue(node, WithdrawalDebited.class));
                case "WithdrawalDebitFailed" -> handleWalletEventUseCase.onWithdrawalDebitFailed(
                        objectMapper.treeToValue(node, WithdrawalDebitFailed.class));
                case "WithdrawalCompensated" -> handleWalletEventUseCase.onWithdrawalCompensated(
                        objectMapper.treeToValue(node, WithdrawalCompensated.class));
                default -> log.debug("Ignoring unrelated wallet.events message of type '{}'", eventType);
            }
        } catch (Exception e) {
            log.error("Failed to process wallet.events message: {}", payload, e);
            throw new RuntimeException(e);
        }
    }
}
