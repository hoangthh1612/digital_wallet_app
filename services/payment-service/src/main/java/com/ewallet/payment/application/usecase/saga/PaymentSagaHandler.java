package com.ewallet.payment.application.usecase.saga;

import com.ewallet.payment.application.port.in.HandleWalletEventUseCase;
import com.ewallet.payment.application.port.out.IdempotencyPort;
import com.ewallet.payment.application.port.out.PaymentGatewayPort;
import com.ewallet.payment.domain.event.DomainEventPublisher;
import com.ewallet.payment.domain.event.WithdrawalCompensated;
import com.ewallet.payment.domain.event.WithdrawalCompensationRequested;
import com.ewallet.payment.domain.event.WithdrawalDebitFailed;
import com.ewallet.payment.domain.event.WithdrawalDebited;
import com.ewallet.payment.domain.model.Payment;
import com.ewallet.payment.domain.model.PaymentId;
import com.ewallet.payment.domain.repository.PaymentRepository;

import java.util.UUID;

/**
 * The withdrawal SAGA's reaction side - an Application Service that
 * drives the Payment aggregate in response to wallet-service's
 * outcomes, and talks to the external payout gateway once (and only
 * once) funds have actually been reserved. Each handler is one local
 * transaction: aggregate mutation + outbox event insert(s).
 */
public class PaymentSagaHandler implements HandleWalletEventUseCase {

    private static final String AGGREGATE_TYPE = "payment";

    private final PaymentRepository paymentRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final IdempotencyPort idempotencyPort;
    private final PaymentGatewayPort paymentGatewayPort;

    public PaymentSagaHandler(PaymentRepository paymentRepository,
                               DomainEventPublisher domainEventPublisher,
                               IdempotencyPort idempotencyPort,
                               PaymentGatewayPort paymentGatewayPort) {
        this.paymentRepository = paymentRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.idempotencyPort = idempotencyPort;
        this.paymentGatewayPort = paymentGatewayPort;
    }

    /** Wallet funds successfully reserved -> now (and only now) attempt the external payout. */
    @Override
    public void onWithdrawalDebited(WithdrawalDebited event) {
        if (guardDuplicate(event.paymentId(), "withdrawal-debited")) return;

        Payment payment = load(event.paymentId());
        payment.markProcessing();
        Payment saved = paymentRepository.save(payment);
        publishDomainEvents(saved);

        PaymentGatewayPort.GatewayResult result = paymentGatewayPort.payout(
                event.paymentId(), event.amount(), saved.getAmount().currency(),
                saved.getMethod().name(), saved.getDestination());

        if (result.approved()) {
            saved.markCompleted(result.reference());
            Payment completed = paymentRepository.save(saved);
            publishDomainEvents(completed); // PaymentCompleted - SAGA ends successfully
        } else {
            saved.markCompensating(result.message());
            Payment compensating = paymentRepository.save(saved);
            domainEventPublisher.publish(AGGREGATE_TYPE, compensating.getId().value().toString(),
                    "WithdrawalCompensationRequested",
                    new WithdrawalCompensationRequested(event.paymentId(), event.walletId(), event.amount()));
        }
    }

    /** Wallet-service could not reserve funds (e.g. insufficient balance) -> SAGA ends, nothing to compensate. */
    @Override
    public void onWithdrawalDebitFailed(WithdrawalDebitFailed event) {
        if (guardDuplicate(event.paymentId(), "withdrawal-debit-failed")) return;

        Payment payment = load(event.paymentId());
        payment.markFailed(event.reason());
        Payment saved = paymentRepository.save(payment);
        publishDomainEvents(saved); // PaymentFailed
    }

    /** Compensating refund confirmed by wallet-service -> SAGA ends as a compensated failure. */
    @Override
    public void onWithdrawalCompensated(WithdrawalCompensated event) {
        if (guardDuplicate(event.paymentId(), "withdrawal-compensated")) return;

        Payment payment = load(event.paymentId());
        payment.markCompensated();
        Payment saved = paymentRepository.save(payment);
        publishDomainEvents(saved); // PaymentCompensated
    }

    private void publishDomainEvents(Payment payment) {
        for (Object domainEvent : payment.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, payment.getId().value().toString(),
                    domainEvent.getClass().getSimpleName(), domainEvent);
        }
    }

    private Payment load(UUID paymentId) {
        PaymentId id = PaymentId.of(paymentId);
        return paymentRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalStateException("Payment not found: " + paymentId));
    }

    private boolean guardDuplicate(UUID paymentId, String step) {
        UUID dedupKey = UUID.nameUUIDFromBytes((paymentId + ":" + step).getBytes());
        if (idempotencyPort.isDuplicate(dedupKey)) {
            return true;
        }
        idempotencyPort.markProcessed(dedupKey);
        return false;
    }
}
