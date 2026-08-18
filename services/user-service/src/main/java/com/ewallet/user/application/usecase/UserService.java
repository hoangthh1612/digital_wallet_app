package com.ewallet.user.application.usecase;

import com.ewallet.user.application.port.in.CreateUserUseCase;
import com.ewallet.user.application.port.in.GetUserUseCase;
import com.ewallet.user.domain.event.DomainEventPublisher;
import com.ewallet.user.domain.exception.DuplicateEmailException;
import com.ewallet.user.domain.exception.UserNotFoundException;
import com.ewallet.user.domain.model.Email;
import com.ewallet.user.domain.model.User;
import com.ewallet.user.domain.model.UserId;
import com.ewallet.user.domain.repository.UserRepository;

import java.util.UUID;

/**
 * Application Service (DDD): thin orchestration only - translates
 * primitive input into Value Objects, delegates every business rule to
 * the User aggregate, persists via the domain repository, and
 * publishes whatever domain events the aggregate raised.
 */
public class UserService implements CreateUserUseCase, GetUserUseCase {

    private final UserRepository userRepository;
    private final DomainEventPublisher domainEventPublisher;

    public UserService(UserRepository userRepository, DomainEventPublisher domainEventPublisher) {
        this.userRepository = userRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public User createUser(String fullName, String email, String phoneNumber, String username) {
        Email validatedEmail = Email.of(email);
        if (userRepository.existsByEmail(validatedEmail)) {
            throw new DuplicateEmailException(validatedEmail);
        }

        User user = User.register(fullName, email, phoneNumber, username);
        User saved = userRepository.save(user);

        for (Object event : saved.pullDomainEvents()) {
            domainEventPublisher.publish(event);
        }

        return saved;
    }

    @Override
    public User getById(UUID id) {
        UserId userId = UserId.of(id);
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
