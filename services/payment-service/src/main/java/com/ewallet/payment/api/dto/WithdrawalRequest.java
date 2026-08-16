package com.ewallet.payment.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record WithdrawalRequest(
        @NotNull UUID walletId,
        @NotNull UUID userId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        String currency,
        /** CARD | BANK_TRANSFER | EWALLET - see {@link com.ewallet.payment.domain.model.PaymentMethod} */
        @NotNull String method,
        /** External payout destination, e.g. a masked card/account number. */
        @NotBlank String destination
) {}
