package com.ewallet.wallet.infrastructure.messaging.kafka;

import com.ewallet.wallet.domain.event.CompensateDebitRequested;
import com.ewallet.wallet.domain.event.CreditRequested;
import com.ewallet.wallet.domain.event.TransferRequested;
import com.ewallet.wallet.application.port.in.HandleTransferSagaUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * Listens to the "transaction.events" topic (populated by
 * transaction-service's outbox via Debezium) and dispatches to the
 * wallet-service SAGA participant. The Kafka message key/header "type"
 * (set by Debezium's EventRouter SMT from the outbox "type" column)
 * tells us which saga step this is.
 */
@Component
public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);

    private final HandleTransferSagaUseCase handleTransferSagaUseCase;
    private final ObjectMapper objectMapper;

    public TransactionEventConsumer(HandleTransferSagaUseCase handleTransferSagaUseCase, ObjectMapper objectMapper) {
        this.handleTransferSagaUseCase = handleTransferSagaUseCase;
        this.objectMapper = objectMapper;
    }

//    @KafkaListener(topics = "transaction.events", groupId = "wallet-service")
//    public void onMessageDeprecated(String payload, @Header(value = "event_type", required = false) byte[] eventTypeHeader) throws JsonProcessingException {
//        log.info("Received transaction.events message: {}", payload);
//        var node = objectMapper.readTree(payload);
//        String eventType = eventTypeHeader != null
//                    ? new String(eventTypeHeader, java.nio.charset.StandardCharsets.UTF_8)
//                    : inferTypeFallback(node);
//        log.info("Received transaction.events message: {}", eventType);
//
//    }
    @KafkaListener(topics = "${ewallet.kafka.topic-transaction-events}", groupId = "wallet-service")
    public void onMessage(String payload,
                           // Debezium's outbox EventRouter SMT copies the outbox "type" column
                           // value onto the Kafka record as an "eventType" header - that's our
                           // routing key, no schema registry required for this demo.
                           @Header(value = "eventType", required = false) byte[] eventTypeHeader
//                           @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        try {
            log.info("Received transaction.events message: {}", payload);
            var node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, java.nio.charset.StandardCharsets.UTF_8)
                    : inferTypeFallback(node);

            switch (eventType) {
                case "TransferRequested" -> handleTransferSagaUseCase.handleTransferRequested(
                        objectMapper.treeToValue(node, TransferRequested.class));
                case "CreditRequested" -> handleTransferSagaUseCase.handleCreditRequested(
                        objectMapper.treeToValue(node, CreditRequested.class));
                case "CompensateDebitRequested" -> handleTransferSagaUseCase.handleCompensateDebitRequested(
                        objectMapper.treeToValue(node, CompensateDebitRequested.class));
                default -> log.warn("Unrecognized transaction event type '{}', skipping: {}", eventType, payload);
            }
        } catch (Exception e) {
            // In production route to a dead-letter topic via a
            // DefaultErrorHandler configured on the listener container
            // factory instead of swallowing here.
            log.error("Failed to process transaction.events message: {}", payload, e);
            throw new RuntimeException(e);
        }
    }

    private String inferTypeFallback(com.fasterxml.jackson.databind.JsonNode node) {
        // Be conservative when the Kafka header is missing: require the
        // presence of an `amount` field for request/compensate events so
        // that failure events (which carry a `reason` field) are not
        // misclassified and accidentally routed to saga handlers.
        if (node.has("fromWalletId") && node.has("toWalletId") && node.has("amount")) return "TransferRequested";
        if (node.has("toWalletId") && node.has("amount")) return "CreditRequested";
        if (node.has("fromWalletId") && node.has("amount")) return "CompensateDebitRequested";
        return "UNKNOWN";
    }
}
