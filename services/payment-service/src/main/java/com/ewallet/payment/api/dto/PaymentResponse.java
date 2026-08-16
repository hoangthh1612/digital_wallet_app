package com.ewallet.payment.api.dto;

import com.ewallet.payment.domain.model.Payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID walletId,
        UUID userId,
        BigDecimal amount,
        String currency,
        String type,
        String method,
        String destination,
        String status,
        String gatewayReference,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId().value(), p.getWalletId().value(), p.getUserId().value(),
                p.getAmount().amount(), p.getAmount().currency(),
                p.getType().name(), p.getMethod().name(), p.getDestination(),
                p.getStatus().name(), p.getGatewayReference(), p.getFailureReason(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
