package com.ewallet.paymentgateway.infrastructure.client.dto;

import java.math.BigDecimal;

/** Payload webhook ma bank simulator POST ve khi giao dich hoan tat (SUCCESS/FAILED) */
public record WebhookEventPayload(
        String event,                // "transaction.success" | "transaction.failed"
        String transactionId,
        String type,                 // DEPOSIT | WITHDRAW
        String status,                // SUCCESS | FAILED
        BigDecimal amount,
        String currency,
        String walletTransactionRef,
        String bankTransactionRef,
        String failureReason,
        String timestamp
) {}
