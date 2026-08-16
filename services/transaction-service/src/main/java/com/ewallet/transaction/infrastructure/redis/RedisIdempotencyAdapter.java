package com.ewallet.transaction.infrastructure.redis;

import com.ewallet.transaction.application.port.out.IdempotencyPort;
import com.ewallet.transaction.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ewallet.transaction.infrastructure.persistence.repository.ProcessedEventJpaRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

@Component
public class RedisIdempotencyAdapter implements IdempotencyPort {

    private static final String KEY_PREFIX = "transaction:processed-event:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ProcessedEventJpaRepository processedEventJpaRepository;

    public RedisIdempotencyAdapter(StringRedisTemplate redisTemplate,
                                    ProcessedEventJpaRepository processedEventJpaRepository) {
        this.redisTemplate = redisTemplate;
        this.processedEventJpaRepository = processedEventJpaRepository;
    }

    @Override
    public boolean isDuplicate(UUID eventId) {
        Boolean cached = redisTemplate.hasKey(KEY_PREFIX + eventId);
        if (Boolean.TRUE.equals(cached)) {
            return true;
        }
        return processedEventJpaRepository.existsById(eventId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markProcessed(UUID eventId) {
        if (!processedEventJpaRepository.existsById(eventId)) {
            ProcessedEventEntity entity = new ProcessedEventEntity();
            entity.setEventId(eventId);
            processedEventJpaRepository.save(entity);
        }
        redisTemplate.opsForValue().set(KEY_PREFIX + eventId, "1", TTL);
    }
}
