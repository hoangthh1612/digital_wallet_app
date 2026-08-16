package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by transaction-service after the source wallet was debited. */
public record CreditRequested(
        UUID transactionId,
        UUID toWalletId,
        BigDecimal amount,
        String currency
) {}
