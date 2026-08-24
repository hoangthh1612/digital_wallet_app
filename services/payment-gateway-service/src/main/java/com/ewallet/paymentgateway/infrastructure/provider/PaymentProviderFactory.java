package com.ewallet.paymentgateway.infrastructure.provider;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentProviderFactory {
    private final Map<String, PaymentProvider> providers;

    public PaymentProviderFactory(List<PaymentProvider> providerList) {
        providers = providerList.stream()
                .collect(Collectors.toMap(
                        PaymentProvider::getProviderName,
                        Function.identity()
                ));
    }

    public PaymentProvider getProvider(String providerName) {
        PaymentProvider provider = providers.get(providerName);
        if (provider == null) {
            throw new IllegalArgumentException("Don't support provider: " + providerName);
        }
        return provider;
    }
}
