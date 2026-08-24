package com.ewallet.paymentgateway.infrastructure.provider.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Yeu cau nap tien gui xuong 1 PaymentProvider cu the (vd BankSimulatorPaymentProvider).
 * linkToken: dinh danh lien ket TK ngan hang <-> vi ma provider can de biet tru tien tu dau -
 * hien dang lay tu PaymentMethod.accountNumber (xem ghi chu trong BankSimulatorPaymentProvider).
 */
public class ProviderDepositRequest {
    private final UUID transactionId;
    private final BigDecimal amount;
    private final String currency;
    private final String linkToken;

    public ProviderDepositRequest(UUID transactionId, BigDecimal amount, String currency, String linkToken) {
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
