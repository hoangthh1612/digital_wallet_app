package com.ewallet.paymentgateway.infrastructure.messaging.kafka;

import com.ewallet.paymentgateway.application.port.in.HandleTopUpSagaUseCase;
import com.ewallet.paymentgateway.application.port.in.HandleWithdrawalSagaUseCase;
import com.ewallet.paymentgateway.domain.event.TopUpRequested;
import com.ewallet.paymentgateway.domain.event.WithdrawalCreditRequested;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

    private final ObjectMapper objectMapper;
    private final HandleTopUpSagaUseCase topUpSagaUseCase;
    private final HandleWithdrawalSagaUseCase withdrawalSagaUseCase;

    @KafkaListener(topics = "transaction.events", groupId = "payment-gateway-service")
    public void onMessage(String payload, @Header(value = "event_type", required = false) byte[] eventTypeHeader) {
        try {
            log.info("Received transaction.events message: {}", payload);
            var node = objectMapper.readTree(payload);
            String eventType = eventTypeHeader != null
                    ? new String(eventTypeHeader, java.nio.charset.StandardCharsets.UTF_8)
                    : inferTypeFallback(node);
            switch (eventType) {
                case "TopUpRequested" -> {
                    TopUpRequested event = objectMapper.treeToValue(node, TopUpRequested.class);
                    topUpSagaUseCase.handleTopUpRequested(event);
                }
                case "WithdrawalCreditRequested" -> {
                    WithdrawalCreditRequested event = objectMapper.treeToValue(node, WithdrawalCreditRequested.class);
                    withdrawalSagaUseCase.handleWithdrawalCreditRequested(event);
                }
                default -> log.debug("Bo qua event_type khong lien quan den payment-gateway: {}", eventType);
            }
        }
        catch (Exception e) {
            log.error("Error processing transaction.events message: {}", payload, e);
        }
    }
    private String inferTypeFallback(JsonNode node) {
        // Be conservative when the Kafka header is missing: require the
        // presence of an `amount` field for request/compensate events so
        // that failure events (which carry a `reason` field) are not
        // misclassified and accidentally routed to saga handlers.
        if (node.has("fromWalletId") && node.has("toWalletId") && node.has("amount")) return "TransferRequested";
        if (node.has("toWalletId") && node.has("amount")) return "CreditRequested";
        if (node.has("fromWalletId") && node.has("amount")) return "CompensateDebitRequested";
        if (node.has("paymentMethodId") && node.has("walletId") && node.has("transactionId") && node.has("amount")) {
            // TopUpRequested va WithdrawalRequested co CUNG shape (khong co truong phan biet loai
            // giao dich) - neu thieu header event_type thi khong the doan an toan (doan sai se nap
            // tien khi dang le phai rut, hoac nguoc lai), nen bo qua thay vi xu ly nham.
            log.warn("Nhan event giong TopUp/WithdrawalRequested nhung thieu header event_type - " +
                    "bo qua de tranh xu ly nham loai giao dich");
        }
        return "UNKNOWN";
    }

}
