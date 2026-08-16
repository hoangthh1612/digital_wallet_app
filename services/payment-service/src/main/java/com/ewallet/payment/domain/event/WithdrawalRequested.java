package com.ewallet.payment.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Integration event published when a withdrawal (external payout) is
 * initiated. Consumed by wallet-service, which attempts to debit
 * (reserve) the funds before payment-service talks to the external
 * gateway - money must never leave the wallet's books before it is
 * actually confirmed reserved.
 */
public record WithdrawalRequested(UUID paymentId, UUID walletId, BigDecimal amount, String currency) {}
