package com.ewallet.wallet.domain.event;

import java.util.UUID;

/** Confirms the compensating (refund) action completed - closes the SAGA as FAILED. */
public record DebitCompensated(UUID transactionId, UUID fromWalletId) {}
