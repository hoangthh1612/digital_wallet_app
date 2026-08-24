package com.ewallet.paymentgateway.infrastructure.idempotency;

import com.ewallet.paymentgateway.application.port.out.IdempotencyPort;
import com.ewallet.paymentgateway.infrastructure.persistence.entity.ProcessedEventEntity;
import com.ewallet.paymentgateway.infrastructure.persistence.repository.ProcessedEventJpaRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.UUID;

/**
 * Redis la fast-path cache/lock cho isDuplicate() (kiem tra nhanh, khong cham DB tren
 * duong xu ly nong). ProcessedEventEntity la ban ghi ben vung, luon duoc ghi trong CUNG
 * transaction voi thay doi nghiep vu (MANDATORY) - neu Redis bi flush, isDuplicate() vAn
 * dung nho fallback xuong DB.
 */
@Component
public class RedisIdempotencyAdapter implements IdempotencyPort {

    private static final String KEY_PREFIX = "payment-gateway:processed-event:";
    private static final Duration TTL = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;
    private final ProcessedEventJpaRepository processedEventJpaRepository;

    public RedisIdempotencyAdapter(StringRedisTemplate redisTemplate,
                                    ProcessedEventJpaRepository processedEventJpaRepository) {
        this.redisTemplate = redisTemplate;
        this.processedEventJpaRepository = processedEventJpaRepository;
    }

    @Override
    public boolean isDuplicate(UUID eventId) {
        Boolean cached = redisTemplate.hasKey(key(eventId));
        if (Boolean.TRUE.equals(cached)) {
            return true;
        }
        // Redis co the da bi flush/mat du lieu - fallback xuong ban ghi ben vung truoc khi ket luan la su kien moi.
        return processedEventJpaRepository.existsById(eventId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markProcessed(UUID eventId) {
        ProcessedEventEntity entity = new ProcessedEventEntity();
        entity.setEventId(eventId);
        processedEventJpaRepository.save(entity);
        redisTemplate.opsForValue().set(key(eventId), "1", TTL);
    }

    private String key(UUID eventId) {
        return KEY_PREFIX + eventId;
    }
}
