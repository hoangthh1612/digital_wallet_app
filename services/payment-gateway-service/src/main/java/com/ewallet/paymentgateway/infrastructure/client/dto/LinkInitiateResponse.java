package com.ewallet.paymentgateway.infrastructure.client.dto;

public record LinkInitiateResponse(
        String linkRequestId,
        String status,
        String otpSentTo,
        String expiresAt,
        String devOtpHint // chi co gia tri o moi truong sandbox cua bank simulator
) {}
