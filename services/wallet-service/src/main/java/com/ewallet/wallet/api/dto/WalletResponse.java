package com.ewallet.wallet.api.dto;


import com.ewallet.wallet.domain.model.Wallet;

import java.math.BigDecimal;
import java.util.UUID;

public record WalletResponse(
        UUID id,
        UUID userId,
        String currency,
        BigDecimal balance,
        String status
) {
    public static WalletResponse from(Wallet w) {
        return new WalletResponse(w.getId().value(), w.getUserId().value(), w.getBalance().currency(), w.getBalance().amount(), w.getStatus().name());
    }
}
