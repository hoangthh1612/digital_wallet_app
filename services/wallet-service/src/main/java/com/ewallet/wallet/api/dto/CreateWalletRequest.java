package com.ewallet.wallet.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateWalletRequest(
        @NotNull UUID userId,
        String currency
) {}
