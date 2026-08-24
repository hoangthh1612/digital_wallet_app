package com.ewallet.paymentgateway.application.port.in;

import com.ewallet.paymentgateway.api.dto.response.ProviderLinkResponse;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkResponse;

import java.util.UUID;

public interface PaymentMethodOpsUseCase {
    ProviderLinkResponse initiateBankLink(UUID walletUserId, String accountNumber, String provider, String type);
    ProviderLinkResponse verifyBankLink(UUID paymentMethodId, UUID userId, String otp);
    LinkResponse getBankLink(String linkId);
}
