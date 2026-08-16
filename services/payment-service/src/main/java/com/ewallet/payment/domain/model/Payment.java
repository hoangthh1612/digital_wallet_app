package com.ewallet.payment.domain.model;

import com.ewallet.payment.domain.event.PaymentCompensated;
import com.ewallet.payment.domain.event.PaymentCompleted;
import com.ewallet.payment.domain.event.PaymentFailed;
import com.ewallet.payment.domain.event.PaymentInitiated;

import java.time.Instant;

/**
 * Aggregate Root / SAGA participant-and-initiator for external money
 * movement. Owns the state machine documented on {@link PaymentStatus}.
 * Every method either fully applies a transition (mutating state +
 * raising the corresponding domain event) or throws - the aggregate can
 * never be observed in a state its own invariants disallow.
 */
public class Payment extends AggregateRoot<PaymentId> {

    private final PaymentId id;
    private final WalletId walletId;
    private final UserId userId;
    private final Money amount;
    private final PaymentType type;
    private final PaymentMethod method;
    private final String destination; // external payout destination (withdrawal only), null for deposits
    private PaymentStatus status;
    private String gatewayReference;
    private String failureReason;
    private Instant createdAt;
    private Instant updatedAt;

    private Payment(PaymentId id, WalletId walletId, UserId userId, Money amount, PaymentType type,
                     PaymentMethod method, String destination, PaymentStatus status, String gatewayReference,
                     String failureReason, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.walletId = walletId;
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.method = method;
        this.destination = destination;
        this.status = status;
        this.gatewayReference = gatewayReference;
        this.failureReason = failureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Opens a new DEPOSIT (external top-up). The aggregate generates its own
     *  identity up front so the PaymentInitiated event raised here always
     *  carries a valid id. */
    public static Payment startDeposit(WalletId walletId, UserId userId, Money amount, PaymentMethod method) {
        PaymentId id = PaymentId.generate();
        Payment p = new Payment(id, walletId, userId, amount, PaymentType.DEPOSIT, method, null,
                PaymentStatus.STARTED, null, null, null, null);
        p.raise(new PaymentInitiated(id.value(), walletId.value(), userId.value(),
                amount.amount(), amount.currency(), PaymentType.DEPOSIT.name()));
        return p;
    }

    /** Opens a new WITHDRAWAL (external payout) - runs as a compensating SAGA. */
    public static Payment startWithdrawal(WalletId walletId, UserId userId, Money amount, PaymentMethod method, String destination) {
        PaymentId id = PaymentId.generate();
        Payment p = new Payment(id, walletId, userId, amount, PaymentType.WITHDRAWAL, method, destination,
                PaymentStatus.STARTED, null, null, null, null);
        p.raise(new PaymentInitiated(id.value(), walletId.value(), userId.value(),
                amount.amount(), amount.currency(), PaymentType.WITHDRAWAL.name()));
        return p;
    }

    /** Reconstitution from persistence - used only by the repository adapter. */
    public static Payment reconstitute(PaymentId id, WalletId walletId, UserId userId, Money amount, PaymentType type,
                                        PaymentMethod method, String destination, PaymentStatus status,
                                        String gatewayReference, String failureReason,
                                        Instant createdAt, Instant updatedAt) {
        return new Payment(id, walletId, userId, amount, type, method, destination, status,
                gatewayReference, failureReason, createdAt, updatedAt);
    }

    /** Withdrawal only: wallet-service confirmed the funds were reserved (debited). */
    public void markProcessing() {
        requireType(PaymentType.WITHDRAWAL);
        requireStatus(PaymentStatus.STARTED);
        this.status = PaymentStatus.PROCESSING;
    }

    /** External gateway approved the charge (deposit) or payout (withdrawal). */
    public void markCompleted(String gatewayReference) {
        if (status != PaymentStatus.STARTED && status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException("Invalid transition: payment " + id + " is " + status + ", expected STARTED or PROCESSING");
        }
        this.status = PaymentStatus.COMPLETED;
        this.gatewayReference = gatewayReference;
        raise(new PaymentCompleted(id.value(), gatewayReference));
    }

    /** External gateway declined the charge (deposit), or wallet-service could not reserve funds (withdrawal). */
    public void markFailed(String reason) {
        if (status != PaymentStatus.STARTED && status != PaymentStatus.PROCESSING) {
            throw new IllegalStateException("Invalid transition: payment " + id + " is " + status + ", expected STARTED or PROCESSING");
        }
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason;
        raise(new PaymentFailed(id.value(), reason));
    }

    /** Withdrawal only: the external payout was declined after funds were already reserved - needs a refund. */
    public void markCompensating(String reason) {
        requireType(PaymentType.WITHDRAWAL);
        requireStatus(PaymentStatus.PROCESSING);
        this.status = PaymentStatus.COMPENSATING;
        this.failureReason = reason;
    }

    /** Withdrawal only: wallet-service confirmed the compensating refund landed - SAGA ends as a compensated failure. */
    public void markCompensated() {
        requireType(PaymentType.WITHDRAWAL);
        requireStatus(PaymentStatus.COMPENSATING);
        this.status = PaymentStatus.COMPENSATED;
        raise(new PaymentCompensated(id.value()));
    }

    private void requireStatus(PaymentStatus expected) {
        if (this.status != expected) {
            throw new IllegalStateException("Invalid SAGA transition: payment " + id + " is " + status + ", expected " + expected);
        }
    }

    private void requireType(PaymentType expected) {
        if (this.type != expected) {
            throw new IllegalStateException("Operation only valid for " + expected + " payments, this is " + type);
        }
    }

    @Override
    public PaymentId getId() { return id; }

    public WalletId getWalletId() { return walletId; }
    public UserId getUserId() { return userId; }
    public Money getAmount() { return amount; }
    public PaymentType getType() { return type; }
    public PaymentMethod getMethod() { return method; }
    public String getDestination() { return destination; }
    public PaymentStatus getStatus() { return status; }
    public String getGatewayReference() { return gatewayReference; }
    public String getFailureReason() { return failureReason; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
