package com.ewallet.user.infrastructure.config;

import com.ewallet.user.domain.event.DomainEventPublisher;
import com.ewallet.user.domain.repository.UserRepository;
import com.ewallet.user.application.usecase.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composition root: wires the framework-agnostic application service
 * to its Spring-managed domain-repository and domain-event adapters.
 */
@Configuration
public class BeanConfig {

    @Bean
    public UserService userService(UserRepository userRepository, DomainEventPublisher domainEventPublisher) {
        return new UserService(userRepository, domainEventPublisher);
    }
}
