package com.ewallet.transaction.api.controller;

import com.ewallet.transaction.api.dto.TransactionResponse;
import com.ewallet.transaction.api.dto.TransferRequest;
import com.ewallet.transaction.application.port.in.GetTransactionUseCase;
import com.ewallet.transaction.application.port.in.InitiateTransferUseCase;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final InitiateTransferUseCase initiateTransferUseCase;
    private final GetTransactionUseCase getTransactionUseCase;

    public TransactionController(InitiateTransferUseCase initiateTransferUseCase,
                                  GetTransactionUseCase getTransactionUseCase) {
        this.initiateTransferUseCase = initiateTransferUseCase;
        this.getTransactionUseCase = getTransactionUseCase;
    }

    /**
     * Kicks off the transfer SAGA and returns immediately with status
     * STARTED - the transfer is completed asynchronously by the
     * choreography across wallet-service <-> transaction-service.
     * Clients should poll GET /{id} (or subscribe to a notification
     * channel in a fuller implementation) to observe the final state.
     */
//    @RequestMapping(name = "/transfer", method = {RequestMethod.OPTIONS, RequestMethod.POST})
    @PostMapping("/transfer")
    public TransactionResponse transfer(@Valid @RequestBody TransferRequest request) {
//        var currency = request.currency() == null ? "VND" : request.currency();
        var transaction = initiateTransferUseCase.initiateTransfer(
                request.fromWalletId(), request.toWalletId(), request.amount(), request.currency());
        return TransactionResponse.from(transaction);
    }
//    @RequestMapping(name = "/deposit", method = {RequestMethod.OPTIONS, RequestMethod.POST})
//    public TransactionResponse deposit(@Valid @RequestBody TransferRequest request) {
//        return null;
//    }
//
//    @RequestMapping(name = "/withdrawal", method = {RequestMethod.OPTIONS, RequestMethod.POST})
//    public TransactionResponse withdrawal(@Valid @RequestBody TransferRequest request) {
//        return transfer(request);
//    }

    @GetMapping("/{id}")
    public TransactionResponse getById(@PathVariable UUID id) {
        return TransactionResponse.from(getTransactionUseCase.getById(id));
    }
}
