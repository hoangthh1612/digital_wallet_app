package com.ewallet.user.domain.model;

import com.ewallet.user.domain.event.UserRegistered;

import java.time.Instant;

/**
 * Aggregate Root for a registered user. Small aggregate by design - it
 * only owns identity/profile data; wallets are a separate aggregate in
 * a separate bounded context (wallet-service), referenced there only
 * by this aggregate's id (UserId), never loaded directly.
 */
public class User extends AggregateRoot<UserId> {

    private final UserId id;
    private String fullName;
    private final Email email;
    private String phoneNumber;
    private UserStatus status;
    private String username;
    private KycStatus kycStatus;
    private Instant createdAt;
    private Instant updatedAt;

    private User(UserId id, String fullName, Email email, String phoneNumber, String username,
                  UserStatus status, KycStatus kycStatus, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.username = username;
        this.status = status;
        this.kycStatus = kycStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory method: registers a new user and raises UserRegistered.
     * The aggregate generates its own identity up front so the event
     * can carry a valid id immediately (see UserId.generate()).
     */
    public static User register(String fullName, String email, String phoneNumber, String username) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("fullName must not be blank");
        }
        UserId id = UserId.generate();
        Email validatedEmail = Email.of(email);
        User user = new User(id, fullName, validatedEmail, phoneNumber, username, UserStatus.ACTIVE, KycStatus.PENDING, null, null);
        user.raise(new UserRegistered(id.value(), validatedEmail.value()));
        return user;
    }

    /** Reconstitution from persistence - used only by the repository adapter. */
    public static User reconstitute(UserId id, String fullName, Email email, String phoneNumber, String username, KycStatus kycStatus,
                                     UserStatus status, Instant createdAt, Instant updatedAt) {
        return new User(id, fullName, email, phoneNumber, username, status, kycStatus,  createdAt, updatedAt);
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    @Override
    public UserId getId() { return id; }

    public String getFullName() { return fullName; }
    public Email getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public UserStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public String getUsername() { return username; }
    public KycStatus getKycStatus() { return kycStatus; }
    public void setKycStatus(KycStatus kycStatus) { this.kycStatus = kycStatus; }
    public void setUsername(String username) { this.username = username; }
}
