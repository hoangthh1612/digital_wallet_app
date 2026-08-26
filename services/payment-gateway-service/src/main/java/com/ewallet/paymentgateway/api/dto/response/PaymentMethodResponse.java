package com.ewallet.paymentgateway.api.dto.response;

import com.ewallet.paymentgateway.domain.model.PaymentMethod;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentMethodResponse {
    public UUID id;
    public String type;
    public String provider;
    public String accountNumber;
    public String accountHolderName;
    public String linkToken;

    public static PaymentMethodResponse fromDomain(PaymentMethod domain) {
        return PaymentMethodResponse.builder()
                .id(domain.getId().value())
                .type(domain.getType().toString())
                .provider(domain.getProvider())
                .accountNumber(domain.getAccountNumber())
                .accountHolderName(domain.getAccountHolderName())
                .linkToken(domain.getLinkToken())
                .build();

    }

}
