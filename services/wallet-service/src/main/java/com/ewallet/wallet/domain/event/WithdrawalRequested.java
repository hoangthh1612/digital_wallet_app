package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by payment-service to kick off a withdrawal - wallet-service must reserve (debit) the funds first. */
public record WithdrawalRequested(UUID paymentId, UUID walletId, BigDecimal amount, String currency) {}
