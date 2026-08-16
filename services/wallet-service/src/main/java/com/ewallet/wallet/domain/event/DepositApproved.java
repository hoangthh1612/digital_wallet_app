package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Emitted by payment-service once an external deposit (top-up) has
 * been approved by its payment gateway. wallet-service is the ONLY
 * consumer, and crediting the wallet here is the ONLY place an
 * external deposit actually changes a balance.
 */
public record DepositApproved(UUID paymentId, UUID walletId, BigDecimal amount, String currency) {}
