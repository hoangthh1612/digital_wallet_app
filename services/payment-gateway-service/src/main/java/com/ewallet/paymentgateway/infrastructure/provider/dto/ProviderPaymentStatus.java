package com.ewallet.paymentgateway.infrastructure.provider.dto;

/** Trang thai chuan hoa (khong phu thuoc provider cu the) tra ve tu 1 loi goi deposit/withdraw. */
public enum ProviderPaymentStatus {
    PENDING_OTP,
    PROCESSING,
    SUCCESS,
    FAILED
}
