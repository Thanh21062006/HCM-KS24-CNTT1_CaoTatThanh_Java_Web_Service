package com.example.hcmk24cntt1_caotatthanh.security;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {
    private static final String PREFIX = "revoked-token:";
    private final ObjectProvider<StringRedisTemplate> redisTemplateProvider;
    private final Map<String, Instant> memoryBlacklist = new ConcurrentHashMap<>();

    public TokenBlacklistService(ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        this.redisTemplateProvider = redisTemplateProvider;
    }

    public void revoke(String token, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }
        StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(PREFIX + token, "revoked", ttl);
                return;
            } catch (DataAccessException ignored) {
                // Local fallback keeps the API usable when Redis is not running in dev/test.
            }
        }
        memoryBlacklist.put(token, expiresAt);
    }

    public boolean isRevoked(String token) {
        cleanupMemory();
        StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
        if (redisTemplate != null) {
            try {
                Boolean exists = redisTemplate.hasKey(PREFIX + token);
                return Boolean.TRUE.equals(exists);
            } catch (DataAccessException ignored) {
                // Fall through to in-memory blacklist.
            }
        }
        return memoryBlacklist.containsKey(token);
    }

    private void cleanupMemory() {
        Instant now = Instant.now();
        memoryBlacklist.entrySet().removeIf(entry -> entry.getValue().isBefore(now));
    }
}
