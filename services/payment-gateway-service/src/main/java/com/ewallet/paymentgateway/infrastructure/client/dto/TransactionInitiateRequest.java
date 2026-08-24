package com.ewallet.paymentgateway.infrastructure.client.dto;

import java.math.BigDecimal;

public record TransactionInitiateRequest(String linkToken, BigDecimal amount, String walletTransactionRef) {}
