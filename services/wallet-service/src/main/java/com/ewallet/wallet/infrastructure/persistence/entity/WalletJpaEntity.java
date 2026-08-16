//package com.ewallet.wallet.infrastructure.persistence.entity;
//
//import jakarta.persistence.*;
//
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.util.UUID;
//
//@Entity
//@Table(name = "wallets")
//public class WalletJpaEntity {
//
//    @Id
//    // No @GeneratedValue: the Wallet aggregate generates its own identity
//    // (see WalletId.generate()) so creation-time domain events can carry
//    // a valid id immediately - the adapter just persists whatever id the
//    // aggregate already has. Trade-off: Spring Data JPA's save() falls
//    // back to entityManager.merge() for entities with a non-null id (it
//    // can't otherwise tell "new" from "existing"), which costs one extra
//    // SELECT-by-id per save compared to a DB-generated key. Acceptable
//    // here given the correctness benefit for creation-time domain events.
//    private UUID id;
//
//    @Column(name = "user_id", nullable = false)
//    private UUID userId;
//
//    @Column(nullable = false)
//    private String currency;
//
//    @Column(nullable = false, precision = 20, scale = 2)
//    private BigDecimal balance;
//
//    @Column(nullable = false)
//    private String status;
//
//    @Version
//    @Column(nullable = false)
//    private long version;
//
//    @Column(name = "created_at", nullable = false)
//    private Instant createdAt;
//
//    @Column(name = "updated_at", nullable = false)
//    private Instant updatedAt;
//
//    @PrePersist
//    void prePersist() {
//        Instant now = Instant.now();
//        createdAt = now;
//        updatedAt = now;
//    }
//
//    @PreUpdate
//    void preUpdate() {
//        updatedAt = Instant.now();
//    }
//
//    // getters/setters
//    public UUID getId() { return id; }
//    public void setId(UUID id) { this.id = id; }
//    public UUID getUserId() { return userId; }
//    public void setUserId(UUID userId) { this.userId = userId; }
//    public String getCurrency() { return currency; }
//    public void setCurrency(String currency) { this.currency = currency; }
//    public BigDecimal getBalance() { return balance; }
//    public void setBalance(BigDecimal balance) { this.balance = balance; }
//    public String getStatus() { return status; }
//    public void setStatus(String status) { this.status = status; }
//    public long getVersion() { return version; }
//    public void setVersion(long version) { this.version = version; }
//    public Instant getCreatedAt() { return createdAt; }
//    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
//    public Instant getUpdatedAt() { return updatedAt; }
//    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
//}
