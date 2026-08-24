package com.ewallet.paymentgateway.infrastructure.webhook;


import com.ewallet.paymentgateway.infrastructure.client.dto.WebhookEventPayload;

/**
 * Implement interface nay bang 1 @Service/@Component trong payment gateway de xu ly
 * nghiep vu thuc te khi nhan webhook tu bank simulator (cong/tru tien vao ledger noi bo,
 * cap nhat trang thai don hang, gui thong bao cho user...).
 *
 * BAT BUOC xu ly idempotent theo transactionId/walletTransactionRef vi webhook co the
 * duoc gui lai (retry) nhieu lan cho cung 1 su kien.
 *
 * Neu khong co bean nao implement interface nay, LoggingBankWebhookHandler (default) se
 * chi log lai su kien - KHONG cap nhat ledger. Phai thay the truoc khi dua len production.
 */
public interface BankWebhookHandler {

    void onTransactionEvent(WebhookEventPayload event);
}
