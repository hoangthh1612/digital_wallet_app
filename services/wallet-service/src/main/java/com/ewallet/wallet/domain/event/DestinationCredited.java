package com.ewallet.wallet.domain.event;

import java.util.UUID;

public record DestinationCredited(UUID transactionId, UUID toWalletId) {}
