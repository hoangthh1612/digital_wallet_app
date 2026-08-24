package com.ewallet.paymentgateway.infrastructure.client.dto;

import java.math.BigDecimal;

public record TransactionResponse(
        String transactionId,
        String type,
        String status,
        BigDecimal amount,
        String currency,
        String walletTransactionRef,
        String bankTransactionRef,
        boolean requiresOtp,
        String devOtpHint,
        String failureReason,
        String createdAt,
        String completedAt
) {}
