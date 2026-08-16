package com.ewallet.wallet.application.port.in;

import com.ewallet.wallet.domain.model.Wallet;
import java.util.UUID;

public interface GetWalletUseCase {
    Wallet getById(UUID id);
}
