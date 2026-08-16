package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.model.Transaction;
import java.math.BigDecimal;
import java.util.UUID;

public interface InitiateTransferUseCase {
    /** Kicks off the SAGA: persists a STARTED transaction + emits TransferRequested via the outbox. */
    Transaction initiateTransfer(UUID fromWalletId, UUID toWalletId, BigDecimal amount, String currency);
}
