package com.ewallet.user.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object - an Email is not "just a String": it's always
 * syntactically valid and normalized (lower-cased), and that
 * invariant is enforced in exactly one place instead of scattered
 * validation annotations across every DTO that happens to carry one.
 */
public final class Email {

    private static final Pattern SIMPLE_EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final String value;

    private Email(String value) {
        Objects.requireNonNull(value, "email must not be null");
        String normalized = value.trim().toLowerCase();
        if (!SIMPLE_EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid email address: " + value);
        }
        this.value = normalized;
    }

    public static Email of(String value) {
        return new Email(value);
    }

    public String value() { return value; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Email other && value.equals(other.value);
    }

    @Override
    public int hashCode() { return value.hashCode(); }

    @Override
    public String toString() { return value; }
}
