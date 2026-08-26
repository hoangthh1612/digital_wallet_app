package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record TopUpCreditRequested(UUID transactionId, UUID walletId, BigDecimal amount, String currency) {
}
