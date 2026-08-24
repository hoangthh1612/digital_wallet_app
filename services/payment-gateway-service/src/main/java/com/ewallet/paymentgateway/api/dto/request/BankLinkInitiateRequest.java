package com.ewallet.paymentgateway.api.dto.request;

import java.util.UUID;

public record BankLinkInitiateRequest(UUID userId, String accountNumber, String provider, String type) {}
