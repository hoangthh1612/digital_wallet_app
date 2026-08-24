package com.ewallet.paymentgateway.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Integration event: nap tien qua PaymentProvider da hoan tat thanh cong. wallet-service cong so du khi nhan duoc. */
public record TopUpCompleted(UUID transactionId, UUID walletId, BigDecimal amount, String currency,
                              String externalTransactionRef) {
}
