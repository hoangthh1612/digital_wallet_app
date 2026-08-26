package com.ewallet.transaction.domain.event;

import java.util.UUID;

/** Integration event: wallet-service confirms the compensating refund for a declined payout has landed. */
public record WithdrawalCompensated(UUID paymentId, UUID walletId) {}
