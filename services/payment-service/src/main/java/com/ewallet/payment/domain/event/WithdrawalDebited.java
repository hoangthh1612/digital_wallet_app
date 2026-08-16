package com.ewallet.payment.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by wallet-service once it has successfully reserved (debited) funds for a withdrawal. */
public record WithdrawalDebited(UUID paymentId, UUID walletId, BigDecimal amount) {}
