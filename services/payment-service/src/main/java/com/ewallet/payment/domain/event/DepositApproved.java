package com.ewallet.payment.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Integration event published once an external deposit (top-up) has
 * been approved by the gateway. Consumed by wallet-service, which
 * credits the target wallet - this is the ONLY point at which an
 * external deposit actually changes a wallet balance.
 */
public record DepositApproved(UUID paymentId, UUID walletId, BigDecimal amount, String currency) {}
