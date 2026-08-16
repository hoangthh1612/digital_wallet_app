package com.ewallet.user.infrastructure.event;

import com.ewallet.user.domain.event.DomainEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Minimal DomainEventPublisher implementation - logs the event (see interface javadoc for rationale). */
@Component
public class LoggingDomainEventPublisher implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingDomainEventPublisher.class);

    @Override
    public void publish(Object domainEvent) {
        log.info("Domain event raised: {}", domainEvent);
    }
}
