package com.ewallet.paymentgateway.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "payment_methods"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentMethodEntity {

    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "wallet_id")
    private UUID walletId;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false, length = 50)
    private String provider;

    @Column(name = "provider_code", length = 20)
    private String providerCode;

    @Column(name = "provider_link_id", length = 64)
    private String providerLinkId;

    @Column(name = "link_token", length = 64)
    private String linkToken;

    @Column(name = "account_number_masked", length = 100)
    private String accountNumberMasked;

    @Column(name = "account_holder_name", length = 150)
    private String accountHolderName;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

//    @Column(columnDefinition = "jsonb")
//    private String metadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @PrePersist
    public void prePersist() {
        if (id == null) id = UUID.randomUUID();
        if (status == null) status = "PENDING";
        createdAt = Instant.now();
    }
}