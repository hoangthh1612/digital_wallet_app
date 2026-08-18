package com.ewallet.user.application.port.in;

import com.ewallet.user.domain.model.User;

/** Inbound port - drives the core from the API layer. */
public interface CreateUserUseCase {
    User createUser(String fullName, String email, String phoneNumber, String username);
}
