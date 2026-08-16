package com.ewallet.transaction.domain.event;

import java.util.UUID;

public record SourceDebitFailed(UUID transactionId, UUID fromWalletId, String reason) {}
