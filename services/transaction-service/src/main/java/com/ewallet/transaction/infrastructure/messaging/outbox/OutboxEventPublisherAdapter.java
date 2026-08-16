package com.ewallet.transaction.infrastructure.messaging.outbox;

import com.ewallet.transaction.domain.event.DomainEventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxEventPublisherAdapter implements DomainEventPublisher {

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
            OutboxEventEntity entity = new OutboxEventEntity();
            entity.setAggregatetype(aggregateType);
            entity.setAggregateid(aggregateId);
            entity.setType(eventType);
            entity.setPayload(objectMapper.writeValueAsString(payload));
            outboxEventRepository.save(entity);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize outbox payload", e);
        }
    }
}
