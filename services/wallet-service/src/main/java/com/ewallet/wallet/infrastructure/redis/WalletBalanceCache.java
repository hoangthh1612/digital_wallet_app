package com.ewallet.wallet.infrastructure.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

/**
 * Write-through Redis cache for wallet balances - lets high-volume
 * "check my balance" reads bypass Postgres. Cache is refreshed on every
 * write (see WalletRepositoryAdapter#save) so it never serves data more
 * stale than the last committed transaction.
 */
@Component
public class WalletBalanceCache {

    private static final String KEY_PREFIX = "wallet:balance:";
    private static final Duration TTL = Duration.ofMinutes(30);

    private final StringRedisTemplate redisTemplate;

    public WalletBalanceCache(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void put(UUID walletId, BigDecimal balance) {
        redisTemplate.opsForValue().set(KEY_PREFIX + walletId, balance.toPlainString(), TTL);
    }

    public BigDecimal get(UUID walletId) {
        String value = redisTemplate.opsForValue().get(KEY_PREFIX + walletId);
        return value != null ? new BigDecimal(value) : null;
    }

    public void evict(UUID walletId) {
        redisTemplate.delete(KEY_PREFIX + walletId);
    }
}
