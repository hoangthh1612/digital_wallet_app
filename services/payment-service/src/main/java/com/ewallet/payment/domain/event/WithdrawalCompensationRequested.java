package com.ewallet.payment.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Integration event published as the compensating action when the
 * external payout is declined AFTER the wallet was already debited.
 * Consumed by wallet-service, which refunds the reserved amount.
 */
public record WithdrawalCompensationRequested(UUID paymentId, UUID walletId, BigDecimal amount) {}
