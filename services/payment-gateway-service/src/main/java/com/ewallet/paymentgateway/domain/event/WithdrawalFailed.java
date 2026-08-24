package com.ewallet.paymentgateway.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Integration event: rut tien qua PaymentProvider that bai. wallet-service can hoan lai (compensate) so du da tru tam. */
public record WithdrawalFailed(UUID transactionId, UUID walletId, BigDecimal amount, String currency, String reason) {
}
