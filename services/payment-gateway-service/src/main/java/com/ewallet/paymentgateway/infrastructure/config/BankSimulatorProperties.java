package com.ewallet.paymentgateway.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "bank-simulator")
public class BankSimulatorProperties {

    private String baseUrl;

    private String clientId;

    private String clientSecret;

    private String webhookSecret;

    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 5000;

    private long webhookMaxTimestampSkewSeconds = 300;

}

