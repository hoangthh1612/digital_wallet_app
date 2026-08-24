package com.ewallet.paymentgateway.infrastructure.client.dto;

public record LinkVerifyRequest(String linkRequestId, String otp) {}
