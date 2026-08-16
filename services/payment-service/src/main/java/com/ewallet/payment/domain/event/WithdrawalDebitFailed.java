package com.ewallet.payment.domain.event;

import java.util.UUID;

/** Emitted by wallet-service when it could not reserve funds for a withdrawal (e.g. insufficient balance). */
public record WithdrawalDebitFailed(UUID paymentId, UUID walletId, String reason) {}
