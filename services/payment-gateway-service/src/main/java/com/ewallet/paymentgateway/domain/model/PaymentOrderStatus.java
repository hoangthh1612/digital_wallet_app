package com.ewallet.paymentgateway.domain.model;

public enum PaymentOrderStatus {
    /** Vua khoi tao, chua goi provider. */
    PENDING,
    /** Provider yeu cau OTP truoc khi hoan tat - cho xac nhan tiep theo. */
    PENDING_OTP,
    /** Provider da nhan giao dich va dang xu ly bat dong bo - cho webhook. */
    PROCESSING,
    /** Trang thai cuoi - thanh cong. */
    COMPLETED,
    /** Trang thai cuoi - that bai. */
    FAILED
}
