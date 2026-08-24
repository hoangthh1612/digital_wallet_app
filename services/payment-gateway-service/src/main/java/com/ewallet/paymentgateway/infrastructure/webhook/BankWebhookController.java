package com.ewallet.paymentgateway.infrastructure.webhook;

import com.ewallet.paymentgateway.infrastructure.client.HmacSignatureUtil;
import com.ewallet.paymentgateway.infrastructure.client.dto.WebhookEventPayload;
import com.ewallet.paymentgateway.infrastructure.config.BankSimulatorProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

/**
 * Endpoint nhan webhook callback tu bank simulator khi giao dich nap/rut hoan tat.
 *
 * QUAN TRONG: URL cua endpoint nay (vd https://payment-gateway.example.com/webhooks/bank-simulator)
 * phai duoc khai bao lam "webhookUrl" khi dang ky wallet client tren bank simulator
 * (xem SETUP.md - buoc dang ky wallet client).
 *
 * Endpoint nay KHONG duoc bao ve boi HMAC request-signing scheme (do la co che cho request
 * DI, khong phai request DEN) - thay vao do tu xac minh header X-Webhook-Signature bang
 * webhookSecret rieng, dong thoi kiem tra do lech thoi gian de chong replay.
 * Nen dat endpoint nay ngoai pham vi cac bo loc auth chung (session/JWT) cua payment gateway,
 * hoac whitelist rieng, vi ben goi (bank simulator) khong the dang nhap nhu user thuong.
 */
@RestController
public class BankWebhookController {

    private static final Logger log = LoggerFactory.getLogger(BankWebhookController.class);

    private final BankSimulatorProperties properties;
    private final BankWebhookHandler handler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BankWebhookController(BankSimulatorProperties properties, BankWebhookHandler handler) {
        this.properties = properties;
        this.handler = handler;
    }

    @PostMapping(value = "/webhooks/bank-simulator", consumes = "application/json")
    public ResponseEntity<String> receiveWebhook(
            @RequestHeader(value = "X-Webhook-Signature", required = false) String signature,
            @RequestBody String rawBody) {

        if (signature == null || signature.isBlank()) {
            log.warn("Webhook don't contain signature, reject handling");
            return ResponseEntity.status(401).body("missing signature");
        }

        String expected = HmacSignatureUtil.hmacSha256Hex(properties.getWebhookSecret(), rawBody);
        if (!HmacSignatureUtil.constantTimeEquals(expected, signature)) {
            log.warn("Webhook signature mismatch, reject handling: expected={}, actual={}", expected, signature);
            return ResponseEntity.status(401).body("invalid signature");
        }

        WebhookEventPayload event;
        try {
            event = objectMapper.readValue(rawBody, WebhookEventPayload.class);
        } catch (Exception e) {
            log.error(": {}", rawBody, e);
            return ResponseEntity.badRequest().body("invalid payload");
        }

        if (event.timestamp() != null && !isWithinAllowedSkew(event.timestamp())) {
            log.warn("Webhook co timestamp lech qua nguong cho phep, co the la replay: {}", event.timestamp());
            return ResponseEntity.status(401).body("timestamp skew too large");
        }

        try {
            handler.onTransactionEvent(event);
        } catch (Exception e) {
            // Log nhung van tra 200 hay 500 tuy chien luoc retry mong muon phia ban.
            // Tra 500 se khien bank simulator retry lai (toi da 3 lan, backoff tang dan).
            log.error("Loi khi xu ly webhook transactionId={}", event.transactionId(), e);
            return ResponseEntity.status(500).body("handler error");
        }

        return ResponseEntity.ok("received");
    }

    private boolean isWithinAllowedSkew(String isoTimestamp) {
        try {
            Instant eventTime = Instant.parse(isoTimestamp);
            long diffSeconds = Math.abs(Instant.now().getEpochSecond() - eventTime.getEpochSecond());
            return diffSeconds <= properties.getWebhookMaxTimestampSkewSeconds();
        } catch (Exception e) {
            // Neu khong parse duoc timestamp thi khong chan (khong de loi format lam mat webhook that)
            return true;
        }
    }
}
