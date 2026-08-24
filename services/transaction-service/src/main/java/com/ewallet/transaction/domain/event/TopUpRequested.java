package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record TopUpRequested(UUID transactionId, UUID walletId, UUID paymentMethodId,
                             BigDecimal amount, String currency) {
}
