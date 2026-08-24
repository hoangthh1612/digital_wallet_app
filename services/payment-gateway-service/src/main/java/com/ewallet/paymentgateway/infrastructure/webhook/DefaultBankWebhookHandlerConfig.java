package com.ewallet.paymentgateway.infrastructure.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DefaultBankWebhookHandlerConfig {

    private static final Logger log = LoggerFactory.getLogger(DefaultBankWebhookHandlerConfig.class);

    /**
     * Chi dung khi chua co bean BankWebhookHandler nao khac trong context.
     * THAY THE bang implementation thuc te (cap nhat ledger, notify user...) truoc khi len production -
     * chi tao 1 @Service implements BankWebhookHandler trong package cua ban, Spring se uu tien dung no.
     */
    @Bean
    @org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean(BankWebhookHandler.class)
    public BankWebhookHandler loggingBankWebhookHandler() {
        return event -> log.warn(
                "[BankWebhookHandler mac dinh - CHUA xu ly ledger] event={} transactionId={} type={} status={} amount={} walletTransactionRef={} bankTransactionRef={} failureReason={}",
                event.event(), event.transactionId(), event.type(), event.status(),
                event.amount(), event.walletTransactionRef(), event.bankTransactionRef(), event.failureReason());
    }
}
