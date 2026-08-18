package com.ewallet.wallet.application.usecase;

import com.ewallet.wallet.domain.event.DomainEventPublisher;
import com.ewallet.wallet.domain.exception.WalletNotFoundException;
import com.ewallet.wallet.domain.model.Money;
import com.ewallet.wallet.domain.model.UserId;
import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;
import com.ewallet.wallet.domain.repository.WalletRepository;
import com.ewallet.wallet.application.port.in.CreateWalletUseCase;
import com.ewallet.wallet.application.port.in.GetWalletUseCase;
import com.ewallet.wallet.application.port.in.TopUpWalletUseCase;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Application Service (DDD): thin orchestration only - translates
 * primitive input into Value Objects, delegates every business rule to
 * the Wallet aggregate, persists via the domain repository, and
 * publishes whatever domain events the aggregate raised. It contains
 * no business logic of its own.
 */
public class WalletService implements CreateWalletUseCase, GetWalletUseCase, TopUpWalletUseCase {

    private static final String AGGREGATE_TYPE = "wallet";

    private final WalletRepository walletRepository;
    private final DomainEventPublisher domainEventPublisher;

    public WalletService(WalletRepository walletRepository, DomainEventPublisher domainEventPublisher) {
        this.walletRepository = walletRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Wallet createWallet(UUID userId, String currency) {
        if(currency.isBlank()) currency = "VND";
        Wallet wallet = Wallet.open(UserId.of(userId), currency);
        return walletRepository.save(wallet);
    }

    @Override
    public Wallet getById(UUID id) {
        WalletId walletId = WalletId.of(id);
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
    }

    @Override
    public Wallet topUp(UUID walletId, BigDecimal amount) {
        WalletId id = WalletId.of(walletId);
        Wallet wallet = walletRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new WalletNotFoundException(id));

        wallet.credit(Money.of(amount, wallet.getBalance().currency()));
        Wallet saved = walletRepository.save(wallet);

        publishDomainEvents(saved);
        return saved;
    }

    private void publishDomainEvents(Wallet wallet) {
        for (Object event : wallet.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, wallet.getId().value().toString(),
                    event.getClass().getSimpleName(), event);
        }
    }
}
