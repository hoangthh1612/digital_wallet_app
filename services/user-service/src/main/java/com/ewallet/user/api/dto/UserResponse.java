package com.ewallet.user.api.dto;

import com.ewallet.user.domain.model.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String fullName,
        String email,
        String phoneNumber,
        String status,
        Instant createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId().value(), u.getFullName(), u.getEmail().value(),
                u.getPhoneNumber(), u.getStatus().name(), u.getCreatedAt());
    }
}
