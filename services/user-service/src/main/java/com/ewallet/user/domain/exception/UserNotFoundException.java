package com.ewallet.user.domain.exception;

import com.ewallet.user.domain.model.UserId;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(UserId id) {
        super("User not found: " + id);
    }
}
