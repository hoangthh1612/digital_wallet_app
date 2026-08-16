package com.ewallet.user.infrastructure.persistence.adapter;

import com.ewallet.user.infrastructure.persistence.entity.UserJpaEntity;
import com.ewallet.user.infrastructure.persistence.repository.UserJpaRepository;
import com.ewallet.user.domain.model.Email;
import com.ewallet.user.domain.model.User;
import com.ewallet.user.domain.model.UserId;
import com.ewallet.user.domain.model.UserStatus;
import com.ewallet.user.domain.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implements the domain-owned UserRepository contract on top of Spring
 * Data JPA, and is the only place that translates between the User
 * aggregate (Value Objects) and its flat relational representation.
 */
@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpaRepository;

    public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = toEntity(user);
        UserJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(UserId id) {
        return jpaRepository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }

    private UserJpaEntity toEntity(User user) {
        UserJpaEntity e = new UserJpaEntity();
        e.setId(user.getId().value());
        e.setFullName(user.getFullName());
        e.setEmail(user.getEmail().value());
        e.setPhoneNumber(user.getPhoneNumber());
        e.setStatus(user.getStatus() != null ? user.getStatus().name() : UserStatus.ACTIVE.name());
        return e;
    }

    private User toDomain(UserJpaEntity e) {
        return User.reconstitute(UserId.of(e.getId()), e.getFullName(), Email.of(e.getEmail()),
                e.getPhoneNumber(), UserStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getUpdatedAt());
    }
}
