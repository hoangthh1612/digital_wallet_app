package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.event.DebitCompensated;
import com.ewallet.transaction.domain.event.DestinationCredited;
import com.ewallet.transaction.domain.event.DestinationCreditFailed;
import com.ewallet.transaction.domain.event.SourceDebited;
import com.ewallet.transaction.domain.event.SourceDebitFailed;

/** Inbound port: the orchestration side of the SAGA, reacting to wallet-service outcomes. */
public interface HandleWalletEventUseCase {
    void onSourceDebited(SourceDebited event);
    void onSourceDebitFailed(SourceDebitFailed event);
    void onDestinationCredited(DestinationCredited event);
    void onDestinationCreditFailed(DestinationCreditFailed event);
    void onDebitCompensated(DebitCompensated event);
}
