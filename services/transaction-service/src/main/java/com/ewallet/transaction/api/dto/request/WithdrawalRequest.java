package com.ewallet.transaction.api.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawalRequest {
    @NotNull
    private UUID requestId;
    @NotNull
    private UUID walletId;
    @NotNull
    private UUID paymentMethodId;
    @DecimalMin(value = "0.01") private BigDecimal amount;
    private String currency;
    private String description;
}
