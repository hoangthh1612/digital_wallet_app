package com.ewallet.payment.domain.event;

import java.util.UUID;

/** Emitted by wallet-service once the compensating refund for a declined payout has landed. */
public record WithdrawalCompensated(UUID paymentId, UUID walletId) {}
