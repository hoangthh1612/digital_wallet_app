package com.ewallet.paymentgateway.api.dto.request;

import java.util.UUID;

public record BankLinkVerifyRequest(UUID userId, String otp) {}
