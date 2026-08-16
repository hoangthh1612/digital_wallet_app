package com.ewallet.wallet.domain.event;

import java.util.UUID;

public record DestinationCreditFailed(UUID transactionId, UUID toWalletId, String reason) {}
