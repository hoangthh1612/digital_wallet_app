package com.ewallet.paymentgateway.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record WithdrawalRequested(UUID transactionId, UUID walletId, UUID paymentMethodId,
                                  BigDecimal amount, String currency) {
}
