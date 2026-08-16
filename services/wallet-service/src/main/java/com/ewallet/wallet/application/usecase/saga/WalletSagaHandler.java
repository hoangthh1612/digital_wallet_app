package com.ewallet.wallet.application.usecase.saga;

import com.ewallet.wallet.domain.event.*;
import com.ewallet.wallet.domain.model.Money;
import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;
import com.ewallet.wallet.domain.repository.WalletRepository;
import com.ewallet.wallet.application.port.in.HandleTransferSagaUseCase;
import com.ewallet.wallet.application.port.out.IdempotencyPort;

import java.util.Optional;
import java.util.UUID;

/**
 * SAGA participant (choreography style) for wallet-service - the
 * Application Service that drives the Wallet aggregate through each
 * step of the transfer process.
 *
 * Each handler method executes ONE local ACID transaction:
 *   1) load the Wallet aggregate (pessimistic lock)
 *   2) ask the aggregate to enforce its own invariants and mutate itself
 *   3) persist the wallet
 *   4) publish whatever domain events the aggregate raised, PLUS the
 *      SAGA integration event carrying the transactionId correlation
 *      (a process-level concern the aggregate itself has no business
 *      knowing about)
 * Steps 3-4 share the same DB transaction/connection as the outbox
 * insert, so either both happen or neither does - the guarantee the
 * outbox pattern depends on. Debezium then asynchronously ships the
 * outbox row to Kafka.
 *
 * Note: @Transactional is applied on the Spring-managed implementation
 * bean rather than here to keep this class portable (see infra wiring).
 */
public class WalletSagaHandler implements HandleTransferSagaUseCase {

    private static final String AGGREGATE_TYPE = "wallet";

    private final WalletRepository walletRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final IdempotencyPort idempotencyPort;

    public WalletSagaHandler(WalletRepository walletRepository,
                              DomainEventPublisher domainEventPublisher,
                              IdempotencyPort idempotencyPort) {
        this.walletRepository = walletRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.idempotencyPort = idempotencyPort;
    }

    /** Step 1 of the saga: attempt to debit the source wallet. */
    @Override
    public void handleTransferRequested(TransferRequested event) {
        if (idempotencyPort.isDuplicate(event.transactionId())) {
            return;
        }

        WalletId fromWalletId = WalletId.of(event.fromWalletId());
        Optional<Wallet> maybeWallet = walletRepository.findByIdForUpdate(fromWalletId);

        if (maybeWallet.isEmpty()) {
            publishDebitFailed(event.transactionId(), event.fromWalletId(), "Source wallet not found");
            idempotencyPort.markProcessed(event.transactionId());
            return;
        }

        Wallet wallet = maybeWallet.get();
        Money amount = Money.of(event.amount(), wallet.getBalance().currency());

        if (!wallet.hasSufficientBalance(amount)) {
            publishDebitFailed(event.transactionId(), event.fromWalletId(), "Insufficient balance");
            idempotencyPort.markProcessed(event.transactionId());
            return;
        }

        try {
            wallet.debit(amount);
            Wallet saved = walletRepository.save(wallet);
            publishDomainEvents(saved);
            domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "SourceDebited",
                    new SourceDebited(event.transactionId(), event.fromWalletId(), event.amount()));
        } catch (IllegalStateException ex) {
            publishDebitFailed(event.transactionId(), event.fromWalletId(), ex.getMessage());
        }
        idempotencyPort.markProcessed(event.transactionId());
    }

    /** Step 2 of the saga: credit the destination wallet. */
    @Override
    public void handleCreditRequested(CreditRequested event) {
        UUID dedupKey = dedupKeyFor(event.transactionId(), "credit");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }

        WalletId toWalletId = WalletId.of(event.toWalletId());
        Optional<Wallet> maybeWallet = walletRepository.findByIdForUpdate(toWalletId);
        if (maybeWallet.isEmpty()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "DestinationCreditFailed",
                    new DestinationCreditFailed(event.transactionId(), event.toWalletId(), "Destination wallet not found"));
        } else {
            Wallet wallet = maybeWallet.get();
            Money amount = Money.of(event.amount(), wallet.getBalance().currency());
            wallet.credit(amount);
            Wallet saved = walletRepository.save(wallet);
            publishDomainEvents(saved);
            domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "DestinationCredited",
                    new DestinationCredited(event.transactionId(), event.toWalletId()));
        }
        idempotencyPort.markProcessed(dedupKey);
    }

    /** Compensating transaction: refund the source wallet after a downstream failure. */
    @Override
    public void handleCompensateDebitRequested(CompensateDebitRequested event) {
        UUID dedupKey = dedupKeyFor(event.transactionId(), "compensate");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }

        WalletId fromWalletId = WalletId.of(event.fromWalletId());
        Wallet wallet = walletRepository.findByIdForUpdate(fromWalletId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot compensate: source wallet missing " + event.fromWalletId()));

        Money amount = Money.of(event.amount(), wallet.getBalance().currency());
        wallet.credit(amount); // refund
        Wallet saved = walletRepository.save(wallet);
        publishDomainEvents(saved);
        domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "DebitCompensated",
                new DebitCompensated(event.transactionId(), event.fromWalletId()));

        idempotencyPort.markProcessed(dedupKey);
    }

    /** Publishes the aggregate's own raised domain events (WalletDebited/WalletCredited) via the outbox. */
    private void publishDomainEvents(Wallet wallet) {
        for (Object domainEvent : wallet.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, wallet.getId().value().toString(),
                    domainEvent.getClass().getSimpleName(), domainEvent);
        }
    }

    private void publishDebitFailed(UUID transactionId, UUID fromWalletId, String reason) {
        domainEventPublisher.publish(AGGREGATE_TYPE, transactionId.toString(), "SourceDebitFailed",
                new SourceDebitFailed(transactionId, fromWalletId, reason));
    }

    private UUID dedupKeyFor(UUID transactionId, String step) {
        return UUID.nameUUIDFromBytes((transactionId + ":" + step).getBytes());
    }
}
