package com.ewallet.paymentgateway.infrastructure.provider;

import com.ewallet.paymentgateway.infrastructure.client.dto.LinkInitiateRequest;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkInitiateResponse;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkResponse;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkVerifyRequest;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderDepositRequest;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderPaymentResult;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderWithdrawRequest;

// Strategy interface
public interface PaymentProvider {
    String getProviderName();
    ProviderPaymentResult deposit(ProviderDepositRequest request);

    ProviderPaymentResult withdraw(ProviderWithdrawRequest request);

    LinkInitiateResponse initialLink(LinkInitiateRequest request);

    LinkResponse verifyLink(LinkVerifyRequest request);

}
