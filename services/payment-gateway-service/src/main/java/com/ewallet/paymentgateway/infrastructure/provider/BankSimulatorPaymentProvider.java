package com.ewallet.paymentgateway.infrastructure.provider;

import com.ewallet.paymentgateway.domain.exception.BankSimulatorClientException;
import com.ewallet.paymentgateway.infrastructure.client.BankSimulatorClient;
import com.ewallet.paymentgateway.infrastructure.client.dto.*;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderDepositRequest;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderPaymentResult;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderPaymentStatus;
import com.ewallet.paymentgateway.infrastructure.provider.dto.ProviderWithdrawRequest;
import org.springframework.stereotype.Component;

/**
 * PaymentProvider adapter goi bank simulator (sandbox) thong qua BankSimulatorClient.
 *
 * getProviderName() PHAI khop chinh xac voi gia tri luu trong PaymentMethod.provider /
 * PaymentOrder.provider de PaymentProviderFactory route dung adapter cho tung phuong thuc
 * thanh toan cua user.
 *
 * GHI CHU THIET KE: BankSimulatorClient.initiateDeposit/initiateWithdraw can 1 "linkToken"
 * (sinh ra tu luong initiateLink()/verifyLink() lien ket TK ngan hang <-> vi truoc do), trong
 * khi PaymentMethod hien chi luu accountNumber. O muc nay ta gia dinh accountNumber cua
 * PaymentMethod chinh la linkToken da duoc lien ket (vd duoc dien vao ngay sau khi flow
 * link/verify hoan tat). Neu sau nay can tach rieng 2 khai niem, them 1 cot linkToken
 * vao PaymentMethodEntity/PaymentMethod thay vi tai dung accountNumber.
 */
@Component
public class BankSimulatorPaymentProvider implements PaymentProvider {

    public static final String PROVIDER_NAME = "BANK_SIMULATOR";

    private final BankSimulatorClient bankSimulatorClient;

    public BankSimulatorPaymentProvider(BankSimulatorClient bankSimulatorClient) {
        this.bankSimulatorClient = bankSimulatorClient;
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public ProviderPaymentResult deposit(ProviderDepositRequest request) {
        try {
            TransactionResponse response = bankSimulatorClient.initiateDeposit(
                    request.getLinkToken(), request.getAmount(), request.getTransactionId().toString());
            return toResult(response);
        } catch (BankSimulatorClientException e) {
            return failed(e);
        }
    }

    @Override
    public ProviderPaymentResult withdraw(ProviderWithdrawRequest request) {
        try {
            TransactionResponse response = bankSimulatorClient.initiateWithdraw(
                    request.getLinkToken(), request.getAmount(), request.getTransactionId().toString());
            return toResult(response);
        } catch (BankSimulatorClientException e) {
            return failed(e);
        }
    }

    @Override
    public LinkInitiateResponse initialLink(LinkInitiateRequest request) {
        try {
            return bankSimulatorClient.initiateLink(request.walletUserId(), request.bankAccountNumber());
        }
        catch (BankSimulatorClientException e) {
            throw new BankSimulatorClientException("Initial link request fail");
        }
    }

    @Override
    public LinkResponse verifyLink(LinkVerifyRequest request) {
        try {
            return bankSimulatorClient.verifyLink(request.linkRequestId(), request.otp());
        }
        catch (BankSimulatorClientException e) {
            throw new BankSimulatorClientException("Verify link request fail");
        }
    }

    private ProviderPaymentResult toResult(TransactionResponse response) {
        return new ProviderPaymentResult(
                response.transactionId(), mapStatus(response), response.amount(),
                response.failureReason(), response.devOtpHint());
    }

    private ProviderPaymentStatus mapStatus(TransactionResponse response) {
        if (response.requiresOtp()) {
            return ProviderPaymentStatus.PENDING_OTP;
        }
        if (response.status() == null) {
            return ProviderPaymentStatus.PROCESSING;
        }
        return switch (response.status().toUpperCase()) {
            case "SUCCESS", "COMPLETED" -> ProviderPaymentStatus.SUCCESS;
            case "FAILED" -> ProviderPaymentStatus.FAILED;
            case "PENDING_OTP" -> ProviderPaymentStatus.PENDING_OTP;
            default -> ProviderPaymentStatus.PROCESSING;
        };
    }

    private ProviderPaymentResult failed(BankSimulatorClientException e) {
        return new ProviderPaymentResult(null, ProviderPaymentStatus.FAILED, null,
                "Goi bank simulator that bai: " + e.getMessage(), null);
    }
}
