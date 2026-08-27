package com.ewallet.wallet.application.usecase.saga;

import com.ewallet.wallet.application.port.in.HandlePaymentSagaUseCase;
import com.ewallet.wallet.application.port.out.IdempotencyPort;
import com.ewallet.wallet.domain.event.*;
import com.ewallet.wallet.domain.model.Money;
import com.ewallet.wallet.domain.model.Wallet;
import com.ewallet.wallet.domain.model.WalletId;
import com.ewallet.wallet.domain.repository.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;

/**
 * SAGA participant for external payments (deposits/withdrawals via
 * payment-service) - the counterpart to {@link WalletSagaHandler}, which
 * handles internal wallet-to-wallet transfers. Kept as a separate class
 * (rather than folded into WalletSagaHandler) because it reacts to a
 * different upstream bounded context (payment.events, not
 * transaction.events) and has its own idempotency keyspace.
 *
 * Each handler method executes ONE local ACID transaction: load the
 * Wallet aggregate (pessimistic lock) -> mutate -> persist -> publish
 * whatever domain events the aggregate raised, plus the SAGA
 * integration event that reports the outcome back to payment-service.
 */
public class PaymentSagaHandler implements HandlePaymentSagaUseCase {

    private static final String AGGREGATE_TYPE = "wallet";
    private static final Logger log = LoggerFactory.getLogger(PaymentSagaHandler.class);

    private final WalletRepository walletRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final IdempotencyPort idempotencyPort;

    public PaymentSagaHandler(WalletRepository walletRepository,
                               DomainEventPublisher domainEventPublisher,
                               IdempotencyPort idempotencyPort) {
        this.walletRepository = walletRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.idempotencyPort = idempotencyPort;
    }

    /** Credits the wallet for an approved external deposit - no compensation needed, the external
     *  charge is already final by the time this event exists. */
    @Override
    public void handleDepositApproved(DepositApproved event) {
        UUID dedupKey = dedupKeyFor(event.paymentId(), "deposit-approved");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }

        WalletId walletId = WalletId.of(event.walletId());
        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() -> new IllegalStateException("Cannot apply deposit: wallet not found " + event.walletId()));

        Money amount = Money.of(event.amount(), wallet.getBalance().currency());
        wallet.credit(amount);
        Wallet saved = walletRepository.save(wallet);
        publishDomainEvents(saved);

        idempotencyPort.markProcessed(dedupKey);
    }

    /** Step 1 of the withdrawal SAGA: attempt to reserve (debit) funds - mirrors handleTransferRequested. */
    @Override
    public void handleWithdrawalRequested(WithdrawalRequested event) {
        UUID dedupKey = dedupKeyFor(event.transactionId(), "withdrawal-requested");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }

        WalletId walletId = WalletId.of(event.walletId());
        Optional<Wallet> maybeWallet = walletRepository.findByIdForUpdate(walletId);

        if (maybeWallet.isEmpty()) {
            publishDebitFailed(event.transactionId(), event.paymentMethodId(), event.walletId(), "Wallet not found");
            idempotencyPort.markProcessed(dedupKey);
            return;
        }

        Wallet wallet = maybeWallet.get();
        Money amount = Money.of(event.amount(), wallet.getBalance().currency());

        if (!wallet.hasSufficientBalance(amount)) {
            publishDebitFailed(event.transactionId(), event.paymentMethodId(), event.walletId(), "Insufficient balance");
            idempotencyPort.markProcessed(dedupKey);
            return;
        }

        try {
            wallet.debit(amount);
            Wallet saved = walletRepository.save(wallet);
            publishDomainEvents(saved);
            domainEventPublisher.publish(AGGREGATE_TYPE, event.paymentMethodId().toString(), "WithdrawalDebited",
                    new WithdrawalDebited(event.transactionId(), event.walletId(),event.paymentMethodId(), event.amount()));
        } catch (IllegalStateException ex) {
            publishDebitFailed(event.transactionId(), event.paymentMethodId(), event.walletId(), ex.getMessage());
        }
        idempotencyPort.markProcessed(dedupKey);
    }

    @Override
    public void handleTopUpRequested(TopUpCreditRequested event) {
        UUID dedupKey = dedupKeyFor(event.transactionId(), "wallet-credit");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }
        log.info("TopUpCreditRequested {}", event.transactionId());
        WalletId walletId = WalletId.of(event.walletId());
        Optional<Wallet> maybeWallet = walletRepository.findByIdForUpdate(walletId);
        if (maybeWallet.isEmpty()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "TopUpCreditFailed",
                    new TopUpCreditFailed(event.transactionId(), event.walletId(), "Wallet not found"));
        } else {
            Wallet wallet = maybeWallet.get();
            Money amount = Money.of(event.amount(), wallet.getBalance().currency());
            wallet.credit(amount);
            Wallet saved = walletRepository.save(wallet);
            publishDomainEvents(saved);
            domainEventPublisher.publish(AGGREGATE_TYPE, event.transactionId().toString(), "TopUpCredited",
                    new TopUpCredited(event.transactionId(), event.walletId()));
        }
        idempotencyPort.markProcessed(dedupKey);
    }

    /** Compensating transaction: refund the wallet after payment-service's external payout was declined. */
    @Override
    public void handleWithdrawalCompensationRequested(WithdrawalCompensationRequested event) {
        UUID dedupKey = dedupKeyFor(event.paymentId(), "withdrawal-compensation-requested");
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return;
        }

        WalletId walletId = WalletId.of(event.walletId());
        Wallet wallet = walletRepository.findByIdForUpdate(walletId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot compensate withdrawal: wallet missing " + event.walletId()));

        Money amount = Money.of(event.amount(), wallet.getBalance().currency());
        wallet.credit(amount); // refund
        Wallet saved = walletRepository.save(wallet);
        publishDomainEvents(saved);
        domainEventPublisher.publish(AGGREGATE_TYPE, event.paymentId().toString(), "WithdrawalCompensated",
                new WithdrawalCompensated(event.paymentId(), event.walletId()));

        idempotencyPort.markProcessed(dedupKey);
    }

    /** Publishes the aggregate's own raised domain events (WalletDebited/WalletCredited) via the outbox. */
    private void publishDomainEvents(Wallet wallet) {
        for (Object domainEvent : wallet.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, wallet.getId().value().toString(),
                    domainEvent.getClass().getSimpleName(), domainEvent);
        }
    }

    private void publishDebitFailed( UUID transactionId, UUID paymentId, UUID walletId, String reason) {
        domainEventPublisher.publish(AGGREGATE_TYPE, paymentId.toString(), "WithdrawalDebitFailed",
                new WithdrawalDebitFailed(transactionId, paymentId, walletId, reason));
    }

    private UUID dedupKeyFor(UUID paymentId, String step) {
        return UUID.nameUUIDFromBytes((paymentId + ":" + step).getBytes());
    }
}
