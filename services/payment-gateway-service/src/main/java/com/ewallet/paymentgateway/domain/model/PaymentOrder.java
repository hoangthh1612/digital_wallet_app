package com.ewallet.paymentgateway.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Aggregate root dai dien cho 1 lenh nap/rut tien qua 1 PaymentProvider cu the.
 * transactionId la khoa tuong quan xuyen he thong (wallet-service sinh ra khi phat
 * TopUpRequested/WithdrawalRequested) - dung de idempotent-match voi ket qua tra ve tu
 * provider hoac tu webhook callback.
 *
 * Vong doi trang thai: PENDING -> (PENDING_OTP | PROCESSING)* -> COMPLETED | FAILED.
 * COMPLETED/FAILED la trang thai cuoi, khong the chuyen tiep sau do.
 */
public class PaymentOrder extends AggregateRoot<UUID> {

    private UUID id;
    private final UUID transactionId;
    private final WalletId walletId;
    private final UUID paymentMethodId;
    private final PaymentOrderType type;
    private final BigDecimal amount;
    private final String currency;
    private PaymentOrderStatus status;
    private final String provider;
    private String externalTransactionRef;
    private String failureReason;
    private LocalDateTime completedAt;

    private PaymentOrder(UUID id, UUID transactionId, WalletId walletId, UUID paymentMethodId,
                          PaymentOrderType type, BigDecimal amount, String currency,
                          PaymentOrderStatus status, String provider) {
        this.id = id;
        this.transactionId = transactionId;
        this.walletId = walletId;
        this.paymentMethodId = paymentMethodId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.provider = provider;
    }

    public static PaymentOrder initiateDeposit(UUID transactionId, WalletId walletId, UUID paymentMethodId,
                                                BigDecimal amount, String currency, String provider) {
        requireValidAmount(amount);
        return new PaymentOrder(null, transactionId, walletId, paymentMethodId, PaymentOrderType.DEPOSIT,
                amount, currency, PaymentOrderStatus.PENDING, provider);
    }

    public static PaymentOrder initiateWithdrawal(UUID transactionId, WalletId walletId, UUID paymentMethodId,
                                                   BigDecimal amount, String currency, String provider) {
        requireValidAmount(amount);
        return new PaymentOrder(null, transactionId, walletId, paymentMethodId, PaymentOrderType.WITHDRAW,
                amount, currency, PaymentOrderStatus.PENDING, provider);
    }

    /** Dung de tai tao aggregate tu persistence - khong validate lai invariant khoi tao. */
    public static PaymentOrder restore(UUID id, UUID transactionId, WalletId walletId, UUID paymentMethodId,
                                        PaymentOrderType type, BigDecimal amount, String currency,
                                        PaymentOrderStatus status, String provider, String externalTransactionRef,
                                        String failureReason, LocalDateTime completedAt) {
        PaymentOrder order = new PaymentOrder(id, transactionId, walletId, paymentMethodId, type, amount,
                currency, status, provider);
        order.externalTransactionRef = externalTransactionRef;
        order.failureReason = failureReason;
        order.completedAt = completedAt;
        return order;
    }

    private static void requireValidAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("So tien phai lon hon 0");
        }
    }

    public void markProcessing(String externalTransactionRef) {
        ensureNotTerminal();
        this.status = PaymentOrderStatus.PROCESSING;
        if (externalTransactionRef != null) this.externalTransactionRef = externalTransactionRef;
    }

    public void markPendingOtp(String externalTransactionRef) {
        ensureNotTerminal();
        this.status = PaymentOrderStatus.PENDING_OTP;
        if (externalTransactionRef != null) this.externalTransactionRef = externalTransactionRef;
    }

    public void markCompleted(String externalTransactionRef) {
        ensureNotTerminal();
        this.status = PaymentOrderStatus.COMPLETED;
        if (externalTransactionRef != null) this.externalTransactionRef = externalTransactionRef;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String reason) {
        ensureNotTerminal();
        this.status = PaymentOrderStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = LocalDateTime.now();
    }

    private void ensureNotTerminal() {
        if (status == PaymentOrderStatus.COMPLETED || status == PaymentOrderStatus.FAILED) {
            throw new IllegalStateException(
                    "PaymentOrder " + transactionId + " da o trang thai cuoi (" + status + "), khong the chuyen tiep");
        }
    }

    /** Goi boi adapter persistence ngay sau lan save dau tien de gan id sinh tu DB. */
    public void assignId(UUID id) {
        this.id = id;
    }

    @Override
    public UUID getId() {
        return id;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public WalletId getWalletId() {
        return walletId;
    }

    public UUID getPaymentMethodId() {
        return paymentMethodId;
    }

    public PaymentOrderType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentOrderStatus getStatus() {
        return status;
    }

    public String getProvider() {
        return provider;
    }

    public String getExternalTransactionRef() {
        return externalTransactionRef;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
