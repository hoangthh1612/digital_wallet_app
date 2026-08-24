package com.ewallet.paymentgateway.infrastructure.config;

import com.ewallet.paymentgateway.infrastructure.client.HmacSigningInterceptor;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
//@EnableConfigurationProperties(BankSimulatorProperties.class)
public class BankSimulatorClientConfig {

    @Bean
    public RestTemplate bankSimulatorRestTemplate(RestTemplateBuilder builder, BankSimulatorProperties properties) {
        return builder
                .rootUri(properties.getBaseUrl())
                .setConnectTimeout(Duration.ofMillis(properties.getConnectTimeoutMs()))
                .setReadTimeout(Duration.ofMillis(properties.getReadTimeoutMs()))
                .additionalInterceptors(new HmacSigningInterceptor(properties))
                .build();
    }
}
