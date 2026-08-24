package com.ewallet.paymentgateway.infrastructure.provider.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** Yeu cau rut tien gui xuong 1 PaymentProvider cu the. Xem ghi chu o ProviderDepositRequest ve linkToken. */
public class ProviderWithdrawRequest {
    private final UUID transactionId;
    private final BigDecimal amount;
    private final String currency;
    private final String linkToken;

    public ProviderWithdrawRequest(UUID transactionId, BigDecimal amount, String currency, String linkToken) {
        this.transactionId = transactionId;
        this.amount = amount;
        this.currency = currency;
        this.linkToken = linkToken;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getLinkToken() {
        return linkToken;
    }
}
