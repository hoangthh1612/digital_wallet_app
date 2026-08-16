package com.ewallet.payment.application.usecase;

import com.ewallet.payment.application.port.in.GetPaymentUseCase;
import com.ewallet.payment.application.port.in.InitiateDepositUseCase;
import com.ewallet.payment.application.port.in.InitiateWithdrawalUseCase;
import com.ewallet.payment.application.port.out.PaymentGatewayPort;
import com.ewallet.payment.domain.event.DepositApproved;
import com.ewallet.payment.domain.event.DomainEventPublisher;
import com.ewallet.payment.domain.event.WithdrawalRequested;
import com.ewallet.payment.domain.exception.PaymentNotFoundException;
import com.ewallet.payment.domain.model.Money;
import com.ewallet.payment.domain.model.Payment;
import com.ewallet.payment.domain.model.PaymentId;
import com.ewallet.payment.domain.model.PaymentMethod;
import com.ewallet.payment.domain.model.UserId;
import com.ewallet.payment.domain.model.WalletId;
import com.ewallet.payment.domain.repository.PaymentRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Application Service (DDD): entry point for both payment flows.
 *
 * Deposit is handled as ONE local transaction plus a synchronous call
 * to the external gateway: since a top-up can only ever succeed by
 * first taking the external payer's money, there is nothing to
 * compensate if the gateway declines - the wallet was never touched.
 *
 * Withdrawal is only the SAGA *initiator* here (mirrors
 * transaction-service's InitiateTransferUseCase): it persists a
 * STARTED payment and emits WithdrawalRequested, then returns
 * immediately. wallet-service reserves the funds asynchronously; the
 * rest of the withdrawal SAGA plays out in PaymentSagaHandler.
 */
public class PaymentService implements InitiateDepositUseCase, InitiateWithdrawalUseCase, GetPaymentUseCase {

    private static final String AGGREGATE_TYPE = "payment";

    private final PaymentRepository paymentRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final PaymentGatewayPort paymentGatewayPort;

    public PaymentService(PaymentRepository paymentRepository,
                           DomainEventPublisher domainEventPublisher,
                           PaymentGatewayPort paymentGatewayPort) {
        this.paymentRepository = paymentRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.paymentGatewayPort = paymentGatewayPort;
    }

    @Override
    public Payment initiateDeposit(UUID walletId, UUID userId, BigDecimal amount, String currency, String method) {
        PaymentMethod paymentMethod = PaymentMethod.valueOf(method);
        Payment payment = Payment.startDeposit(WalletId.of(walletId), UserId.of(userId),
                Money.of(amount, currency), paymentMethod);
        Payment saved = paymentRepository.save(payment);
        publishDomainEvents(saved); // PaymentInitiated

        PaymentGatewayPort.GatewayResult result = paymentGatewayPort.charge(
                saved.getId().value(), amount, currency, method);

        if (result.approved()) {
            saved.markCompleted(result.reference());
            Payment completed = paymentRepository.save(saved);
            publishDomainEvents(completed); // PaymentCompleted

            // Integration event: this is the only trigger that ever credits a
            // wallet from an external deposit - published only after the
            // gateway has unambiguously approved the charge.
            domainEventPublisher.publish(AGGREGATE_TYPE, completed.getId().value().toString(), "DepositApproved",
                    new DepositApproved(completed.getId().value(), walletId, amount, currency));
            return completed;
        } else {
            saved.markFailed(result.message());
            Payment failed = paymentRepository.save(saved);
            publishDomainEvents(failed); // PaymentFailed
            return failed;
        }
    }

    @Override
    public Payment initiateWithdrawal(UUID walletId, UUID userId, BigDecimal amount, String currency,
                                       String method, String destination) {
        PaymentMethod paymentMethod = PaymentMethod.valueOf(method);
        Payment payment = Payment.startWithdrawal(WalletId.of(walletId), UserId.of(userId),
                Money.of(amount, currency), paymentMethod, destination);
        Payment saved = paymentRepository.save(payment);
        publishDomainEvents(saved); // PaymentInitiated

        domainEventPublisher.publish(AGGREGATE_TYPE, saved.getId().value().toString(), "WithdrawalRequested",
                new WithdrawalRequested(saved.getId().value(), walletId, amount, currency));

        return saved;
    }

    @Override
    public Payment getById(UUID id) {
        PaymentId paymentId = PaymentId.of(id);
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
    }

    private void publishDomainEvents(Payment payment) {
        for (Object event : payment.pullDomainEvents()) {
            domainEventPublisher.publish(AGGREGATE_TYPE, payment.getId().value().toString(),
                    event.getClass().getSimpleName(), event);
        }
    }
}
