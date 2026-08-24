package com.ewallet.paymentgateway.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Integration event: rut tien qua PaymentProvider da hoan tat thanh cong (da cong vao TK ngan hang). */
public record WithdrawalCompleted(UUID transactionId, UUID walletId, BigDecimal amount, String currency,
                                   String externalTransactionRef) {
}
