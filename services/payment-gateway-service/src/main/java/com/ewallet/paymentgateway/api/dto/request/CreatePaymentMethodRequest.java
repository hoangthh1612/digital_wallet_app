package com.ewallet.paymentgateway.api.dto.request;

import com.ewallet.paymentgateway.domain.model.CreatePaymentMethod;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePaymentMethodRequest {
    private String type;
    private UUID userId;
    private String provider;
    private String accountNumber;
    private String accountName;


    public CreatePaymentMethod toDomain() {
        return new CreatePaymentMethod(type, userId, provider, accountNumber, accountName);
    }

}
