package com.ewallet.paymentgateway.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

/** Integration event: nap tien qua PaymentProvider that bai. wallet-service dung de compensate/thong bao user. */
public record TopUpFailed(UUID transactionId, UUID walletId, BigDecimal amount, String currency, String reason) {
}
