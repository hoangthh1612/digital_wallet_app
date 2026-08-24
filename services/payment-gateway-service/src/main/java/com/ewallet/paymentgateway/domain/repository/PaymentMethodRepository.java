package com.ewallet.paymentgateway.domain.repository;

import com.ewallet.paymentgateway.api.dto.response.ProviderLinkResponse;
import com.ewallet.paymentgateway.domain.model.PaymentMethod;

import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodRepository {
    public PaymentMethod save(PaymentMethod paymentMethod);
    public Optional<PaymentMethod> findById(String id);
    public PaymentMethod findByIdAndUserId(UUID id, UUID userId);
    public ProviderLinkResponse initialLink(UUID userId, String accountNumber, String provider, String type);
    public ProviderLinkResponse verifyLink(UUID paymentMethodId, UUID userId, String otp);
}
