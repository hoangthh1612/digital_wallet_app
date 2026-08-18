package com.ewallet.wallet.api.controller;

import com.ewallet.wallet.api.dto.CreateWalletRequest;
import com.ewallet.wallet.api.dto.TopUpRequest;
import com.ewallet.wallet.api.dto.WalletResponse;

import com.ewallet.wallet.application.port.in.CreateWalletUseCase;
import com.ewallet.wallet.application.port.in.GetWalletUseCase;
import com.ewallet.wallet.application.port.in.TopUpWalletUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final CreateWalletUseCase createWalletUseCase;
    private final GetWalletUseCase getWalletUseCase;
    private final TopUpWalletUseCase topUpWalletUseCase;

    public WalletController(CreateWalletUseCase createWalletUseCase,
                             GetWalletUseCase getWalletUseCase,
                             TopUpWalletUseCase topUpWalletUseCase) {
        this.createWalletUseCase = createWalletUseCase;
        this.getWalletUseCase = getWalletUseCase;
        this.topUpWalletUseCase = topUpWalletUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WalletResponse create(@Valid @RequestBody CreateWalletRequest request) {
//        var currency = request.currency() == null ? "VND" : request.currency();
        return WalletResponse.from(createWalletUseCase.createWallet(request.userId(), request.currency()));
    }

    @GetMapping("/{id}")
    public WalletResponse getById(@PathVariable UUID id) {
        return WalletResponse.from(getWalletUseCase.getById(id));
    }

    @PostMapping("/{id}/topup")
    public WalletResponse topUp(@PathVariable UUID id, @Valid @RequestBody TopUpRequest request) {
        return WalletResponse.from(topUpWalletUseCase.topUp(id, request.amount()));
    }
}
