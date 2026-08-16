package com.ewallet.transaction.application.port.in;

import com.ewallet.transaction.domain.model.Transaction;
import java.util.UUID;

public interface GetTransactionUseCase {
    Transaction getById(UUID id);
}
