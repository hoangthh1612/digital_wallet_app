package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by transaction-service as the SAGA compensating action when credit fails. */
public record CompensateDebitRequested(
        UUID transactionId,
        UUID fromWalletId,
        BigDecimal amount
) {}
