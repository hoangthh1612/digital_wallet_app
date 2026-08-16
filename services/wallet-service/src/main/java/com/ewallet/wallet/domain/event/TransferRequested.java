package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by transaction-service when a transfer saga starts. */
public record TransferRequested(
        UUID transactionId,
        UUID fromWalletId,
        UUID toWalletId,
        BigDecimal amount,
        String currency
) {}
