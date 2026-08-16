package com.ewallet.transaction.domain.event;

import java.util.UUID;

public record DebitCompensated(UUID transactionId, UUID fromWalletId) {}
