package com.ewallet.paymentgateway.infrastructure.client;

import com.ewallet.paymentgateway.infrastructure.config.BankSimulatorProperties;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/**
 * Tu dong gan header X-Client-Id / X-Timestamp / X-Signature cho MOI request
 * RestTemplate gui di, dung dinh dang ma bank-simulator (HmacAuthFilter) yeu cau.
 */
public class HmacSigningInterceptor implements ClientHttpRequestInterceptor {

    private final BankSimulatorProperties properties;

    public HmacSigningInterceptor(BankSimulatorProperties properties) {
        this.properties = properties;
    }

    @Override
    public ClientHttpResponse intercept(@NotNull HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String method = request.getMethod().name();
        String path = request.getURI().getPath(); // KHONG bao gom query string, dung khop voi server
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String bodyStr = body == null || body.length == 0 ? "" : new String(body, StandardCharsets.UTF_8);

        String signingString = HmacSignatureUtil.buildSigningString(method, path, timestamp, bodyStr);
        String signature = HmacSignatureUtil.hmacSha256Hex(properties.getClientSecret(), signingString);

        request.getHeaders().set("X-Client-Id", properties.getClientId());
        request.getHeaders().set("X-Timestamp", timestamp);
        request.getHeaders().set("X-Signature", signature);

        return execution.execute(request, body);
    }
}
