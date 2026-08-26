package com.ewallet.wallet.domain.event;

import java.util.UUID;

public record TopUpCreditFailed(UUID transactionId, UUID walletId, String reason) {
}
