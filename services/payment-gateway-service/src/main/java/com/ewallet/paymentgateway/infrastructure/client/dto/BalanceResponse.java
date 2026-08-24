package com.ewallet.paymentgateway.infrastructure.client.dto;

import java.math.BigDecimal;

public record BalanceResponse(
        String linkId,
        String bankAccountMasked,
        BigDecimal balance,
        String currency
) {}
