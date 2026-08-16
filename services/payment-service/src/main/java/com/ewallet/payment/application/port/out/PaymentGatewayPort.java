package com.ewallet.payment.application.port.out;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Outbound port to the external payment world (card networks, bank
 * rails, e-wallet providers, ...). payment-service's domain/application
 * layers only ever see this contract, never a concrete provider SDK -
 * a real implementation (Stripe, VNPay, a bank's payout API, ...) can
 * be swapped in without touching a single line of business logic.
 */
public interface PaymentGatewayPort {

    /** Attempts to charge an external payment method for a deposit. */
    GatewayResult charge(UUID paymentId, BigDecimal amount, String currency, String method);

    /** Attempts to pay out to an external destination for a withdrawal. */
    GatewayResult payout(UUID paymentId, BigDecimal amount, String currency, String method, String destination);

    record GatewayResult(boolean approved, String reference, String message) {
        public static GatewayResult approved(String reference) {
            return new GatewayResult(true, reference, "approved");
        }
        public static GatewayResult declined(String reason) {
            return new GatewayResult(false, null, reason);
        }
    }
}
