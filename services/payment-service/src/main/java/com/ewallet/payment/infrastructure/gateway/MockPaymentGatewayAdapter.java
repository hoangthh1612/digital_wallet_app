package com.ewallet.payment.infrastructure.gateway;

import com.ewallet.payment.application.port.out.PaymentGatewayPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Stand-in for a real external payment provider (Stripe, a card
 * network, a bank's payout API, ...). A production deployment would
 * replace this single class with an adapter that calls the provider's
 * SDK/API - nothing in the domain or application layers would need to
 * change, since they only depend on the {@link PaymentGatewayPort}
 * contract.
 *
 * Deterministic demo/test rule (mirrors this repo's existing "transfer
 * to a nonexistent wallet" trick for exercising the transfer SAGA's
 * compensating path): a charge/payout is DECLINED when the amount's
 * cents component is exactly .13, or when {@code method} is
 * "BANK_TRANSFER" and {@code destination}/reference ends with the
 * literal text "DECLINE". Everything else is approved. This lets a
 * caller deterministically exercise both the deposit-FAILED path and
 * the withdrawal-COMPENSATED path without any special configuration.
 */
@Component
public class MockPaymentGatewayAdapter implements PaymentGatewayPort {

    private static final Logger log = LoggerFactory.getLogger(MockPaymentGatewayAdapter.class);
    private static final BigDecimal DECLINE_CENTS = new BigDecimal("0.13");

    @Override
    public GatewayResult charge(UUID paymentId, BigDecimal amount, String currency, String method) {
        log.info("Charging external {} method for payment {}: {} {}", method, paymentId, amount, currency);
        if (isTestDecline(amount, null)) {
            return GatewayResult.declined("Card declined by issuer (simulated)");
        }
        return GatewayResult.approved(syntheticReference("chg"));
    }

    @Override
    public GatewayResult payout(UUID paymentId, BigDecimal amount, String currency, String method, String destination) {
        log.info("Paying out via external {} for payment {}: {} {} -> {}", method, paymentId, amount, currency, destination);
        if (isTestDecline(amount, destination)) {
            return GatewayResult.declined("Payout rejected by destination (simulated)");
        }
        return GatewayResult.approved(syntheticReference("pay"));
    }

    private boolean isTestDecline(BigDecimal amount, String destination) {
        boolean magicAmount = amount.remainder(BigDecimal.ONE).compareTo(DECLINE_CENTS) == 0;
        boolean magicDestination = destination != null && destination.toUpperCase().endsWith("DECLINE");
        return magicAmount || magicDestination;
    }

    private String syntheticReference(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
}
