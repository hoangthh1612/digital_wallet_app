package com.ewallet.wallet.infrastructure.redis;

import com.ewallet.wallet.application.port.out.IdempotencyPort;
import com.ewallet.wallet.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ewallet.wallet.infrastructure.persistence.repository.ProcessedEventJpaRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/**
 * Two-tier idempotency guard:
 *  - Redis: fast, cheap "have we seen this event id" check (TTL'd cache,
 *    also usable as a distributed lock across multiple consumer instances).
 *  - Postgres processed_event table: durable source of truth, written in
 *    the SAME local transaction as the business mutation + outbox insert,
 *    so a Redis flush/restart can never cause a duplicate side effect.
 */
@Component
public class RedisIdempotencyAdapter implements IdempotencyPort {

    private static final String KEY_PREFIX = "wallet:processed-event:";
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
        // fall back to the durable DB ledger (covers cold Redis cache)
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
