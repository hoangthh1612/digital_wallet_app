package com.ewallet.paymentgateway.infrastructure.client.dto;

public record LinkInitiateRequest(String walletUserId, String bankAccountNumber) {}
