package com.ewallet.transaction.domain.event;

import java.util.UUID;

/** Integration event: wallet-service could not reserve funds for a withdrawal (e.g. insufficient balance). */
public record WithdrawalDebitFailed(UUID transactionId,UUID walletId, UUID paymentMethodId, String reason) {}
