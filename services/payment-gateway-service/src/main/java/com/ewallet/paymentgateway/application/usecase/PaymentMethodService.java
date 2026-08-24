package com.ewallet.paymentgateway.application.usecase;

import com.ewallet.paymentgateway.api.dto.response.ProviderLinkResponse;
import com.ewallet.paymentgateway.application.port.in.PaymentMethodOpsUseCase;
import com.ewallet.paymentgateway.domain.repository.PaymentMethodRepository;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkResponse;

import java.util.UUID;

public class PaymentMethodService implements PaymentMethodOpsUseCase {
    private final PaymentMethodRepository paymentMethodRepository;


    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }


    @Override
    public ProviderLinkResponse initiateBankLink(UUID userId, String accountNumber, String provider, String type) {
        return paymentMethodRepository.initialLink(userId, accountNumber, provider, type);
    }

    @Override
    public ProviderLinkResponse verifyBankLink(UUID paymentMethodId, UUID userId, String otp) {
        return paymentMethodRepository.verifyLink(paymentMethodId, userId, otp);
    }

    @Override
    public LinkResponse getBankLink(String linkId) {
        return null;
    }
}
