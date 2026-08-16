package com.ewallet.transaction.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record CreditRequested(UUID transactionId, UUID toWalletId, BigDecimal amount, String currency) {}
