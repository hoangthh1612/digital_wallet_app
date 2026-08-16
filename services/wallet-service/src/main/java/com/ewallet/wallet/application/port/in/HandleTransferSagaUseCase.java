package com.ewallet.wallet.application.port.in;

import com.ewallet.wallet.domain.event.CompensateDebitRequested;
import com.ewallet.wallet.domain.event.CreditRequested;
import com.ewallet.wallet.domain.event.TransferRequested;

/**
 * Inbound port for the SAGA participant side of wallet-service.
 * Each method performs a LOCAL transaction: business-table update +
 * outbox event insert, atomically.
 */
public interface HandleTransferSagaUseCase {
    void handleTransferRequested(TransferRequested event);
    void handleCreditRequested(CreditRequested event);
    void handleCompensateDebitRequested(CompensateDebitRequested event);
}
