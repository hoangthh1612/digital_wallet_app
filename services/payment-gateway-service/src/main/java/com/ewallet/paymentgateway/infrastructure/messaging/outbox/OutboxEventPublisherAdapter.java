package com.ewallet.paymentgateway.infrastructure.messaging.outbox;

import com.ewallet.paymentgateway.domain.event.DomainEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements the outbound DomainEventPublisher by writing to the local
 * outbox table. MANDATORY propagation ensures this insert can only run
 * as part of an already-open transaction (the one started by the
 * saga-handler use case around the business-table write) - if there is
 * none, this throws rather than silently opening a new, disconnected
 * transaction, which would defeat the atomicity guarantee.
 */
@Component
public class OutboxEventPublisherAdapter implements DomainEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxEventPublisherAdapter.class);
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OutboxEventPublisherAdapter(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(String aggregateType, String aggregateId, String eventType, Object payload) {
        try {
            log.info("Publishing event {} for aggregate {} of type {}", eventType, aggregateId, aggregateType);
            OutboxEventEntity entity = new OutboxEventEntity();
            entity.setAggregateType(aggregateType);
            entity.setAggregateId(aggregateId);
            entity.setType(eventType);
            entity.setPayload(objectMapper.writeValueAsString(payload));
            outboxEventRepository.save(entity);
            log.info("Event {} for aggregate {} of type {} published", eventType, aggregateId, aggregateType);
        } catch (Exception e) {
            log.error("Failed to serialize outbox payload", e);
            throw new IllegalStateException("Failed to serialize outbox payload", e);
        }
    }
}
