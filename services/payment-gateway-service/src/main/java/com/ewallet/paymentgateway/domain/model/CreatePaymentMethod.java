package com.ewallet.paymentgateway.domain.model;

import java.util.UUID;

public class CreatePaymentMethod {
    private String type;
    private UUID userId;
    private String provider;
    private String accountNumber;
    private String accountName;

    public CreatePaymentMethod(String type, UUID userId, String provider, String accountNumber, String accountName) {
        this.type = type;
        this.userId = userId;
        this.provider = provider;
        this.accountNumber = accountNumber;
        this.accountName = accountName;
    }


    public String getAccountName() {
        return accountName;
    }
    public String getAccountNumber() {
        return accountNumber;
    }
    public String getProvider() {
        return provider;
    }
    public UUID getUserId() {
        return userId;
    }
    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
    public void setProvider(String provider) {
        this.provider = provider;
    }
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

}
