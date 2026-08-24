package com.ewallet.paymentgateway.infrastructure.client.dto;

public record LinkResponse(
        String linkId,
        String linkToken,
        String status,
        String bankAccountMasked,
        String ownerName,
        String activatedAt
) {}
