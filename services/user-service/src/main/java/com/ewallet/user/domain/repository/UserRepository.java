package com.ewallet.user.domain.repository;

import com.ewallet.user.domain.model.Email;
import com.ewallet.user.domain.model.User;
import com.ewallet.user.domain.model.UserId;

import java.util.Optional;

/** Repository interface for the User aggregate - owned by the domain layer. */
public interface UserRepository {
    User save(User user);
    Optional<User> findById(UserId id);
    boolean existsByEmail(Email email);
}
