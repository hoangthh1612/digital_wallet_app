package com.ewallet.paymentgateway.api.dto.response;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProviderLinkResponse {
    private UUID paymentMethodId;
    private String status;
    private String accountNumberMasked;
    private String accountHolderName;
    private String otpSentTo;
    private String devOtpHint;
    private Instant activatedAt;
}
