package com.ewallet.paymentgateway.domain.model;

import java.util.UUID;

public class PaymentMethod {
    private PaymentMethodId id;
    private UUID userId;
    private PaymentMethodType type;
    private String provider;
    private String accountNumber;
    private String accountHolderName;
    private String linkToken;
    private PaymentMethodStatus status;

    public PaymentMethod() {}
    public PaymentMethod(PaymentMethodId id, UUID userId, PaymentMethodType type, String provider, String accountNumber, String accountHolderName, String bankCode, PaymentMethodStatus status) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.provider = provider;
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.linkToken = linkToken;
        this.status = status;
    }
    public PaymentMethodId getId() {
        return id;
    }
    public UUID getUserId() {
        return userId;
    }
    public PaymentMethodType getType() {
        return type;
    }
    public String getProvider() {
        return provider;
    }
    public String getAccountNumber() {
        return accountNumber;
    }
    public String getAccountHolderName() {
        return accountHolderName;
    }
    public String getLinkToken() {
        return linkToken;
    }
    public PaymentMethodStatus getStatus() {
        return status;
    }
    public void setStatus(PaymentMethodStatus status) {
        this.status = status;
    }
    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
    public void setLinkToken(String linkToken) {
        this.linkToken = linkToken;
    }
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    public void setProvider(String provider) {
        this.provider = provider;
    }
    public void setType(PaymentMethodType type) {
        this.type = type;
    }
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    public void setId(PaymentMethodId id) {
        this.id = id;
    }

}
