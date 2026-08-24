package com.ewallet.paymentgateway.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OptConfirmRequest {
    @NotBlank(message = "otp cannot be blank")
    private String otp;
}
