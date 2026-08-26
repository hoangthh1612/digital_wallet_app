package com.ewallet.wallet.domain.event;

import java.util.UUID;

public record TopUpCredited(UUID transactionId, UUID walletId) {
}
