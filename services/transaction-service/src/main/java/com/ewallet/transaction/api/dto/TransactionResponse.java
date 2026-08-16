package com.ewallet.transaction.api.dto;

import com.ewallet.transaction.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID fromWalletId,
        UUID toWalletId,
        BigDecimal amount,
        String currency,
        String status,
        String failureReason,
        Instant createdAt,
        Instant updatedAt
) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId().value(), t.getFromWalletId().value(), t.getToWalletId().value(), t.getAmount().amount(),
                t.getAmount().currency(), t.getStatus().name(), t.getFailureReason(), t.getCreatedAt(), t.getUpdatedAt());
    }
}
