package com.ewallet.paymentgateway.infrastructure.client;

import com.ewallet.paymentgateway.domain.exception.BankSimulatorClientException;
import com.ewallet.paymentgateway.infrastructure.client.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class BankSimulatorClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BankSimulatorClient(RestTemplate bankSimulatorRestTemplate) {
        this.restTemplate = bankSimulatorRestTemplate;
    }

    // ---------------------------------------------------------------
    // Account linking
    // ---------------------------------------------------------------

    public LinkInitiateResponse initiateLink(String walletUserId, String bankAccountNumber) {
        var request = new LinkInitiateRequest(walletUserId, bankAccountNumber);
        return execute(() -> restTemplate.postForObject("/api/v1/link/initiate", request, LinkInitiateResponse.class));
    }

    public LinkResponse verifyLink(String linkRequestId, String otp) {
        var request = new LinkVerifyRequest(linkRequestId, otp);
        return execute(() -> restTemplate.postForObject("/api/v1/link/verify", request, LinkResponse.class));
    }

    public LinkResponse getLink(String linkId) {
        return execute(() -> restTemplate.getForObject("/api/v1/link/{linkId}", LinkResponse.class, linkId));
    }

    public LinkResponse revokeLink(String linkId) {
        return execute(() -> restTemplate.exchange("/api/v1/link/{linkId}", HttpMethod.DELETE,
                HttpEntity.EMPTY, LinkResponse.class, linkId).getBody());
    }

    // ---------------------------------------------------------------
    // Balance
    // ---------------------------------------------------------------

    public BalanceResponse getBalance(String linkToken) {
        return execute(() -> restTemplate.getForObject(
                "/api/v1/accounts/balance?linkToken={linkToken}", BalanceResponse.class, linkToken));
    }

    // ---------------------------------------------------------------
    // Deposit / Withdraw
    // ---------------------------------------------------------------

    /** Nap tien vao vi (tru tien tu TK ngan hang). Neu amount >= nguong OTP cua bank simulator,
     *  response tra ve se co status=PENDING_OTP -> can goi tiep confirmTransaction(). */
    public TransactionResponse initiateDeposit(String linkToken, BigDecimal amount, String walletTransactionRef) {
        var request = new TransactionInitiateRequest(linkToken, amount, walletTransactionRef);
        return execute(() -> restTemplate.postForObject("/api/v1/transactions/deposit", request, TransactionResponse.class));
    }

    /** Rut tien tu vi ve TK ngan hang (cong tien vao TK ngan hang). */
    public TransactionResponse initiateWithdraw(String linkToken, BigDecimal amount, String walletTransactionRef) {
        var request = new TransactionInitiateRequest(linkToken, amount, walletTransactionRef);
        return execute(() -> restTemplate.postForObject("/api/v1/transactions/withdraw", request, TransactionResponse.class));
    }

    public TransactionResponse confirmTransaction(String transactionId, String otp) {
        var request = new TransactionConfirmRequest(otp);
        return execute(() -> restTemplate.postForObject(
                "/api/v1/transactions/{id}/confirm", request, TransactionResponse.class, transactionId));
    }

    public TransactionResponse getTransaction(String transactionId) {
        return execute(() -> restTemplate.getForObject("/api/v1/transactions/{id}", TransactionResponse.class, transactionId));
    }

    public TransactionPageResponse getTransactionHistory(String linkId, int page, int size) {
        String url = linkId == null
                ? "/api/v1/transactions?page={page}&size={size}"
                : "/api/v1/transactions?linkId={linkId}&page={page}&size={size}";
        Map<String, Object> vars = linkId == null
                ? Map.of("page", page, "size", size)
                : Map.of("linkId", linkId, "page", page, "size", size);
        return execute(() -> restTemplate.getForObject(url, TransactionPageResponse.class, vars));
    }

    // ---------------------------------------------------------------

    private interface Call<T> { T run(); }

    private <T> T execute(Call<T> call) {
        try {
            return call.run();
        } catch (RestClientResponseException e) {
            String errorCode = "HTTP_" + e.getStatusCode().value();
            String message = e.getMessage();
            try {
                Map<?, ?> body = objectMapper.readValue(e.getResponseBodyAsString(), Map.class);
                if (body.get("errorCode") != null) errorCode = String.valueOf(body.get("errorCode"));
                if (body.get("message") != null) message = String.valueOf(body.get("message"));
            } catch (Exception ignored) {
                // response khong phai JSON chuan cua bank simulator, giu nguyen message goc
            }
            throw new BankSimulatorClientException(
                    "Bank simulator tra ve loi: " + message, e.getStatusCode().value(), errorCode, e);
        } catch (Exception e) {
            throw new BankSimulatorClientException("Khong the goi bank simulator: " + e.getMessage(), null, null, e);
        }
    }
}
