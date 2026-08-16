package com.ewallet.wallet.application.port.in;

import com.ewallet.wallet.domain.model.Wallet;
import java.math.BigDecimal;
import java.util.UUID;

public interface TopUpWalletUseCase {
    Wallet topUp(UUID walletId, BigDecimal amount);
}
