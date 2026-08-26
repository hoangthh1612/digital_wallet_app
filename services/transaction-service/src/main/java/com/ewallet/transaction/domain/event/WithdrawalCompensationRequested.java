package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Emitted by payment-service when the external payout was declined after the wallet was already debited - triggers a refund. */
public record WithdrawalCompensationRequested(UUID paymentId, UUID walletId, BigDecimal amount) {}
