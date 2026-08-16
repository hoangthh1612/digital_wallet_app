package com.ewallet.wallet.domain.event;

import java.math.BigDecimal;
import java.util.UUID;

public record SourceDebited(UUID transactionId, UUID fromWalletId, BigDecimal amount) {}
