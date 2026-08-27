package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Integration event: wallet-service successfully reserved (debited) funds for a withdrawal. */
public record WithdrawalDebited(UUID transactionId, UUID walletId, UUID paymentMethodId,  BigDecimal amount) {}
