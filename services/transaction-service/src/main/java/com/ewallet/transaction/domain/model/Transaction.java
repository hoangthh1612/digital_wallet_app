package com.ewallet.transaction.domain.model;

import com.ewallet.transaction.domain.event.*;

import java.time.Instant;
import java.util.UUID;

/**
 * The SAGA Aggregate Root: owns the transfer's state machine and is the
 * single place its transition rules are enforced. Every method either
 * fully applies a transition (mutating state + raising the
 * corresponding domain event) or throws - there is no way to observe
 * the aggregate in a state its own invariants disallow.
 *
 *   PENDING --(markSourceDebited)--> SOURCE_DEBITED --(markCompleted)--> COMPLETED
 *      |                                  |
 *      (markFailed)                       (markCompensating)
 *      v                                  v
 *    FAILED                         COMPENSATING --(markCompensated)--> COMPENSATED
 */
public class Transaction extends AggregateRoot<TransactionId> {

    private final TransactionId id;
    private final WalletId fromWalletId;
    private final WalletId toWalletId;
    private final Money amount;
    private TransactionStatus status;
    private String idempotencyKey;
    private TransactionType type;
    private String failureReason;
    private Instant createdAt;
    private Instant updatedAt;

    private Transaction(TransactionId id, WalletId fromWalletId, WalletId toWalletId, Money amount,
                         TransactionStatus status, TransactionType type, String idempotencyKey, String failureReason, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.amount = amount;
        this.status = status;
        this.type = type;
        this.idempotencyKey = idempotencyKey;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method: opens a new transfer SAGA. The aggregate generates
     * its own identity up front (rather than waiting for the database)
     * so the TransactionStarted domain event, raised right here, can
     * always carry a valid transactionId.
     */
    public static Transaction start(WalletId fromWalletId, WalletId toWalletId, Money amount) {
        if (fromWalletId.equals(toWalletId)) {
            throw new IllegalArgumentException("Cannot transfer to the same wallet");
        }
        TransactionId id = TransactionId.generate();
        String idempotencyKey = UUID.randomUUID().toString();

        Transaction t = new Transaction(id, fromWalletId, toWalletId, amount, TransactionStatus.PENDING, TransactionType.TRANSFER, idempotencyKey, null, null, null);
        t.raise(new TransactionStarted(id.value(), fromWalletId.value(), toWalletId.value(), amount.amount(), amount.currency()));
        return t;
    }
    public static Transaction initiateTopUp(WalletId walletId, UUID paymentMethodId, Money amount) {
        TransactionId id = TransactionId.generate();
        String idempotencyKey = UUID.randomUUID().toString();

        Transaction t = new Transaction(id, null, walletId, amount, TransactionStatus.PENDING, TransactionType.TOPUP, idempotencyKey, null, null, null);
        t.raise(new TopUpStarted(id.value(), walletId.value(), paymentMethodId, amount.amount(), amount.currency()));
        return t;
    }
    public static Transaction initiateWithdrawal(WalletId walletId, UUID paymentMethodId, Money amount) {
        TransactionId id = TransactionId.generate();
        String idempotencyKey = UUID.randomUUID().toString();

        Transaction t = new Transaction(id, walletId, null, amount, TransactionStatus.PENDING, TransactionType.WITHDRAWAL, idempotencyKey, null, null, null);
        t.raise(new WithdrawalStarted(id.value(), walletId.value(), paymentMethodId, amount.amount(), amount.currency()));
        return t;
    }

    /** Reconstitution from persistence - used only by the repository adapter. */
    public static Transaction reconstitute(TransactionId id, WalletId fromWalletId, WalletId toWalletId, Money amount,
                                            TransactionStatus status, TransactionType type, String idempotencyKey, String failureReason,
                                            Instant createdAt, Instant updatedAt) {
        return new Transaction(id, fromWalletId, toWalletId, amount, status, type,idempotencyKey, failureReason, createdAt, updatedAt);
    }

    // ---- SAGA state transitions (domain invariants) ----

    public void markSourceDebited() {
        requireStatus(TransactionStatus.PENDING);
        this.status = TransactionStatus.SOURCE_DEBITED;
    }

    public void markFailed(String reason) {
        requireStatus(TransactionStatus.PENDING);
        this.status = TransactionStatus.FAILED;
        this.failureReason = reason;
        raise(new TransactionFailed(id.value(), reason));
    }

    public void markCompleted() {
        requireStatus(TransactionStatus.SOURCE_DEBITED);
        this.status = TransactionStatus.COMPLETED;
        raise(new TransactionCompleted(id.value()));
    }

    public void markCompensating(String reason) {
        requireStatus(TransactionStatus.SOURCE_DEBITED);
        this.status = TransactionStatus.COMPENSATING;
        this.failureReason = reason;
    }

    public void markCompensated() {
        requireStatus(TransactionStatus.COMPENSATING);
        this.status = TransactionStatus.COMPENSATED;
        raise(new TransactionCompensated(id.value()));
    }

    private void requireStatus(TransactionStatus expected) {
        if (this.status != expected) {
            throw new IllegalStateException(
                    "Invalid SAGA transition: transaction " + id + " is " + status + ", expected " + expected);
        }
    }

    @Override
    public TransactionId getId() { return id; }

    public WalletId getFromWalletId() { return fromWalletId; }
    public WalletId getToWalletId() { return toWalletId; }
    public Money getAmount() { return amount; }
    public TransactionStatus getStatus() { return status; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}
