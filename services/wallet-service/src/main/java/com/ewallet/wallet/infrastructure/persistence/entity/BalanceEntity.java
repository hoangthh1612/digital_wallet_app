package com.ewallet.wallet.infrastructure.persistence.entity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "balances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceEntity {
    @Id
    @Column(name = "wallet_id")
    private UUID walletId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "wallet_id")
    private WalletEntity wallet;

    @Column(name = "available", nullable = false, precision = 20, scale = 4)
    @Builder.Default
    private BigDecimal available = BigDecimal.ZERO;

    @Column(name = "held", nullable = false, precision = 20, scale = 4)
    @Builder.Default
    private BigDecimal held = BigDecimal.ZERO;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    //    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @PrePersist
    void prePersist() {
        updatedAt = Instant.now();

    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
