package com.ewallet.wallet.domain.model;

import com.ewallet.wallet.domain.event.WalletCredited;
import com.ewallet.wallet.domain.event.WalletDebited;
import com.ewallet.wallet.domain.exception.InsufficientBalanceException;

import java.time.Instant;

/**
 * Aggregate Root for money movement. All balance mutations go through
 * this class so its invariants - never active+negative, never mutate
 * a non-ACTIVE wallet - hold at the end of every public method. Nothing
 * outside the aggregate (application services, adapters) is allowed to
 * set balance/status directly; that's why the fields have no public
 * setters.
 */
public class Wallet extends AggregateRoot<WalletId> {

    private final WalletId id;
    private final UserId userId;
    private Money balance;
    private WalletStatus status;
    private long version;
    private Instant createdAt;
    private Instant updatedAt;

    private Wallet(WalletId id, UserId userId, Money balance, WalletStatus status,
                    long version, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
        this.status = status;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Factory method - the only way to bring a new Wallet into existence.
     *  The aggregate generates its own identity up front (rather than
     *  waiting for the database) for consistency with other aggregates
     *  in this system whose creation-time domain events need a valid id
     *  immediately (see transaction-service's Transaction aggregate). */
    public static Wallet open(UserId userId, String currency) {
        return new Wallet(WalletId.generate(), userId, Money.zero(currency), WalletStatus.ACTIVE, 0L, null, null);
    }

    /** Reconstitution from persistence - used only by the repository adapter. */
    public static Wallet reconstitute(WalletId id, UserId userId, Money balance, WalletStatus status,
                                       long version, Instant createdAt, Instant updatedAt) {
        return new Wallet(id, userId, balance, status, version, createdAt, updatedAt);
    }

    /** Debits the wallet, enforcing the "active + sufficient funds" invariant, and raises WalletDebited. */
    public void debit(Money amount) {
        requireActive();
        if (!balance.isGreaterThanOrEqualTo(amount)) {
            throw new InsufficientBalanceException("Insufficient balance in wallet " + id);
        }
        this.balance = balance.subtract(amount);
        raise(new WalletDebited(id.value(), amount.amount(), amount.currency()));
    }

    /** Credits the wallet, enforcing the "active" invariant, and raises WalletCredited. */
    public void credit(Money amount) {
        requireActive();
        this.balance = balance.add(amount);
        raise(new WalletCredited(id.value(), amount.amount(), amount.currency()));
    }

    public boolean hasSufficientBalance(Money amount) {
        return balance.isGreaterThanOrEqualTo(amount);
    }

    private void requireActive() {
        if (status != WalletStatus.ACTIVE) {
            throw new IllegalStateException("Wallet is not active: " + id);
        }
    }

    @Override
    public WalletId getId() {
        return id;
    }

    public UserId getUserId() { return userId; }
    public Money getBalance() { return balance; }
    public WalletStatus getStatus() { return status; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
