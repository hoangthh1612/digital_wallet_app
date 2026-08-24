package com.ewallet.paymentgateway.infrastructure.provider.dto;

import java.math.BigDecimal;

/** Ket qua chuan hoa tra ve tu PaymentProvider sau khi goi API nap/rut. */
public class ProviderPaymentResult {
    private final String externalTransactionRef;
    private final ProviderPaymentStatus status;
    private final BigDecimal amount;
    private final String failureReason;
    private final String devOtpHint;

    public ProviderPaymentResult(String externalTransactionRef, ProviderPaymentStatus status, BigDecimal amount,
                                  String failureReason, String devOtpHint) {
        this.externalTransactionRef = externalTransactionRef;
        this.status = status;
        this.amount = amount;
        this.failureReason = failureReason;
        this.devOtpHint = devOtpHint;
    }

    public String getExternalTransactionRef() {
        return externalTransactionRef;
    }

    public ProviderPaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public String getDevOtpHint() {
        return devOtpHint;
    }
}
