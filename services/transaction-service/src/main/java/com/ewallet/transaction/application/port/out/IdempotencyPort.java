package com.ewallet.transaction.application.port.out;

import java.util.UUID;

public interface IdempotencyPort {
    boolean isDuplicate(UUID eventId);
    void markProcessed(UUID eventId);
}
