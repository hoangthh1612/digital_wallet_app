package com.ewallet.paymentgateway.infrastructure.persistence.adapter;

import com.ewallet.paymentgateway.api.dto.response.ProviderLinkResponse;
import com.ewallet.paymentgateway.domain.exception.BankLinkNotActiveException;
import com.ewallet.paymentgateway.domain.model.PaymentMethod;
import com.ewallet.paymentgateway.domain.model.PaymentMethodId;
import com.ewallet.paymentgateway.domain.model.PaymentMethodStatus;
import com.ewallet.paymentgateway.domain.model.PaymentMethodType;
import com.ewallet.paymentgateway.domain.repository.PaymentMethodRepository;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkInitiateRequest;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkResponse;
import com.ewallet.paymentgateway.infrastructure.client.dto.LinkVerifyRequest;
import com.ewallet.paymentgateway.infrastructure.persistence.entity.PaymentMethodEntity;
import com.ewallet.paymentgateway.infrastructure.persistence.repository.PaymentMethodJpaRepository;
import com.ewallet.paymentgateway.infrastructure.provider.PaymentProvider;
import com.ewallet.paymentgateway.infrastructure.provider.PaymentProviderFactory;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public class PaymentMethodRepoAdapter implements PaymentMethodRepository {
    private final PaymentMethodJpaRepository jpaRepository;
    private final PaymentProviderFactory paymentProviderFactory;
    public PaymentMethodRepoAdapter(PaymentMethodJpaRepository paymentMethodJpaRepository, PaymentProviderFactory paymentProviderFactory) {
        this.jpaRepository = paymentMethodJpaRepository;
        this.paymentProviderFactory = paymentProviderFactory;
    }

    @Override
    public PaymentMethod save(PaymentMethod paymentMethod) {
        var entity = toEntity(paymentMethod);
        var saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<PaymentMethod> findById(String id) {
        UUID uuid;
        try {
            uuid = UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        return jpaRepository.findById(uuid).map(this::toDomain);
    }

    @Override
    public PaymentMethod findByIdAndUserId(UUID id, UUID userId) {
        var entity = jpaRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BankLinkNotActiveException("Bank link not active for user: " + userId));
        return toDomain(entity);
    }

    @Override
    public ProviderLinkResponse initialLink(UUID userId, String accountNumber, String provider, String type) {
        var paymentProvider = paymentProviderFactory.getProvider(provider);
        LinkInitiateRequest request = new LinkInitiateRequest(userId.toString(), accountNumber);
        var res = paymentProvider.initialLink(request);
        var entity = PaymentMethodEntity.builder()
                .accountNumberMasked(accountNumber)
                .provider(provider)
                .userId(userId)
                .providerLinkId(res.linkRequestId())
                .status(PaymentMethodStatus.PENDING.toString())
                .type(type)
                .build();
        var saved = jpaRepository.save(entity);
        return ProviderLinkResponse.builder()
                .paymentMethodId(saved.getId())
                .accountNumberMasked(saved.getAccountNumberMasked())
                .devOtpHint(res.devOtpHint())
                .otpSentTo(userId.toString())
                .status(saved.getStatus()).build();
    }

    @Override
    public ProviderLinkResponse verifyLink(UUID paymentMethodId, UUID userId, String otp) {
        var entity = jpaRepository.findByIdAndUserId(paymentMethodId, userId)
                .orElseThrow(() -> new BankLinkNotActiveException("Bank link not active for user: " + userId));
        if(!entity.getStatus().equals(PaymentMethodStatus.PENDING.toString())) {
            throw new BankLinkNotActiveException("Bank link not active for user: " + userId);
        }
        var paymentProvider = paymentProviderFactory.getProvider(entity.getProvider());

        LinkVerifyRequest request = new LinkVerifyRequest(entity.getProviderLinkId(), otp);
        LinkResponse res = paymentProvider.verifyLink(request);

        entity.setStatus(PaymentMethodStatus.ACTIVE.toString());
        entity.setLinkToken(res.linkToken());
        entity.setAccountNumberMasked(res.bankAccountMasked());
        entity.setAccountHolderName(res.ownerName());
        entity.setActivatedAt(Instant.now());
        jpaRepository.save(entity);
        return ProviderLinkResponse.builder()
                .paymentMethodId(entity.getId())
                .accountNumberMasked(entity.getAccountNumberMasked())
                .devOtpHint(otp)
                .otpSentTo(userId.toString())
                .status(entity.getStatus())
                .activatedAt(entity.getActivatedAt()).build();


    }

    private PaymentMethodEntity toEntity(PaymentMethod paymentMethod) {
        return PaymentMethodEntity.builder()
                .userId(paymentMethod.getUserId())
                .provider(paymentMethod.getProvider())
                .type(paymentMethod.getType().toString())
                .accountHolderName(paymentMethod.getAccountHolderName())
                .accountNumberMasked(paymentMethod.getAccountNumber())
                .build();
    }
    private PaymentMethod toDomain(PaymentMethodEntity entity) {
        var domain = new PaymentMethod();
        domain.setId(PaymentMethodId.of(entity.getId()));
        domain.setUserId(entity.getUserId());
        domain.setType(PaymentMethodType.valueOf(entity.getType()));
        domain.setProvider(entity.getProvider());
        domain.setAccountHolderName(entity.getAccountHolderName());
        domain.setAccountNumber(entity.getAccountNumberMasked());
        domain.setStatus(PaymentMethodStatus.valueOf(entity.getStatus()));
        domain.setLinkToken(entity.getLinkToken());
        return domain;

    }
}
