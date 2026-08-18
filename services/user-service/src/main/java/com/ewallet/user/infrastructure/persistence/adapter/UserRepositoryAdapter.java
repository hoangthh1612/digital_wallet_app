package com.ewallet.user.infrastructure.persistence.adapter;

import com.ewallet.user.domain.model.*;
import com.ewallet.user.infrastructure.persistence.entity.UserEntity;
import com.ewallet.user.infrastructure.persistence.repository.UserJpaRepository;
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
        UserEntity entity = toEntity(user);
        UserEntity saved = jpaRepository.save(entity);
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

    private UserEntity toEntity(User user) {
        UserEntity e = new UserEntity();
        e.setId(user.getId().value());
        e.setFullName(user.getFullName());
        e.setEmail(user.getEmail().value());
        e.setPhoneNumber(user.getPhoneNumber());
        e.setUsername(user.getUsername());
        e.setStatus(user.getStatus() != null ? user.getStatus().name() : UserStatus.ACTIVE.name());
        e.setKycStatus(user.getKycStatus() != null ? user.getKycStatus().name() : KycStatus.PENDING.name());
        return e;
    }

    private User toDomain(UserEntity e) {
        return User.reconstitute(UserId.of(e.getId()), e.getFullName(), Email.of(e.getEmail()),
                e.getPhoneNumber(), e.getUsername(), KycStatus.valueOf(e.getKycStatus()), UserStatus.valueOf(e.getStatus()), e.getCreatedAt(), e.getUpdatedAt());
    }
}
