package com.ewallet.payment.api.controller;

import com.ewallet.payment.api.dto.DepositRequest;
import com.ewallet.payment.api.dto.PaymentResponse;
import com.ewallet.payment.api.dto.WithdrawalRequest;
import com.ewallet.payment.application.port.in.GetPaymentUseCase;
import com.ewallet.payment.application.port.in.InitiateDepositUseCase;
import com.ewallet.payment.application.port.in.InitiateWithdrawalUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final InitiateDepositUseCase initiateDepositUseCase;
    private final InitiateWithdrawalUseCase initiateWithdrawalUseCase;
    private final GetPaymentUseCase getPaymentUseCase;

    public PaymentController(InitiateDepositUseCase initiateDepositUseCase,
                              InitiateWithdrawalUseCase initiateWithdrawalUseCase,
                              GetPaymentUseCase getPaymentUseCase) {
        this.initiateDepositUseCase = initiateDepositUseCase;
        this.initiateWithdrawalUseCase = initiateWithdrawalUseCase;
        this.getPaymentUseCase = getPaymentUseCase;
    }

    /**
     * External top-up: charges the given method via the (mocked) payment
     * gateway and, if approved, credits the wallet. The gateway call is
     * synchronous, so the response already reflects the final outcome
     * (COMPLETED or FAILED) - no polling required for deposits.
     */
    @PostMapping("/deposits")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse deposit(@Valid @RequestBody DepositRequest request) {
        var currency = request.currency() == null ? "VND" : request.currency();
        var payment = initiateDepositUseCase.initiateDeposit(
                request.walletId(), request.userId(), request.amount(), currency, request.method());
        return PaymentResponse.from(payment);
    }

    /**
     * External payout: kicks off the withdrawal SAGA and returns
     * immediately with status STARTED. wallet-service reserves the funds
     * asynchronously before the external gateway is ever contacted;
     * clients should poll GET /{id} to observe the final outcome
     * (COMPLETED, FAILED, or COMPENSATED).
     */
    @PostMapping("/withdrawals")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentResponse withdraw(@Valid @RequestBody WithdrawalRequest request) {
        var currency = request.currency() == null ? "VND" : request.currency();
        var payment = initiateWithdrawalUseCase.initiateWithdrawal(
                request.walletId(), request.userId(), request.amount(), currency, request.method(), request.destination());
        return PaymentResponse.from(payment);
    }

    @GetMapping("/{id}")
    public PaymentResponse getById(@PathVariable UUID id) {
        return PaymentResponse.from(getPaymentUseCase.getById(id));
    }
}
