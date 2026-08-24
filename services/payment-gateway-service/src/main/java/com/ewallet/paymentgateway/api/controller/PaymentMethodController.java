package com.ewallet.paymentgateway.api.controller;

import com.ewallet.paymentgateway.api.dto.request.BankLinkInitiateRequest;
import com.ewallet.paymentgateway.api.dto.request.BankLinkVerifyRequest;
import com.ewallet.paymentgateway.api.dto.response.ProviderLinkResponse;
import com.ewallet.paymentgateway.application.port.in.PaymentMethodOpsUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-methods")
public class PaymentMethodController {
    private final PaymentMethodOpsUseCase paymentMethodOpsUseCase;

    public PaymentMethodController(PaymentMethodOpsUseCase paymentMethodOpsUseCase) {
        this.paymentMethodOpsUseCase = paymentMethodOpsUseCase;
    }


    @PostMapping("/initial-link")
    public ProviderLinkResponse initiateBankLink(@RequestBody BankLinkInitiateRequest request) {
        return paymentMethodOpsUseCase.initiateBankLink(request.userId(), request.accountNumber(), request.provider(), request.type());
    }

    @PostMapping("/{paymentMethodId}/verify")
    public ProviderLinkResponse verifyBankLink(@PathVariable UUID paymentMethodId, @Valid @RequestBody BankLinkVerifyRequest request) {
        return paymentMethodOpsUseCase.verifyBankLink(paymentMethodId, request.userId(), request.otp());
    }
}
