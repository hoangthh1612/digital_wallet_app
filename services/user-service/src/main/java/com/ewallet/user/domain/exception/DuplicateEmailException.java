package com.ewallet.user.domain.exception;

import com.ewallet.user.domain.model.Email;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(Email email) {
        super("Email already registered: " + email);
    }
}
