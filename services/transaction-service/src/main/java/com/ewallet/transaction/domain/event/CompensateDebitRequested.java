package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record CompensateDebitRequested(UUID transactionId, UUID fromWalletId, BigDecimal amount) {}
