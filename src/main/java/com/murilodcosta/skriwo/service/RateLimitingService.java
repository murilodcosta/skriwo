package com.murilodcosta.skriwo.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.murilodcosta.skriwo.exception.RateLimitExceededException;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.time.Duration;

/**
 * In-memory per-IP rate limiting service backed by Bucket4j token buckets and Caffeine expiring cache.
 */
@Service
public class RateLimitingService {

    @Getter
    public enum OperationType {
        WRITE(60),
        READ(120),
        STREAM(30);

        private final long capacityPerMinute;

        OperationType(long capacityPerMinute) {
            this.capacityPerMinute = capacityPerMinute;
        }
    }

    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
            .expireAfterAccess(Duration.ofMinutes(10))
            .maximumSize(50_000)
            .build();

    public void checkRateLimit(String clientIp, OperationType operationType) {
        String key = clientIp + ":" + operationType.name();
        Bucket bucket = buckets.get(key, k -> createBucket(operationType));

        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
        if (!probe.isConsumed()) {
            long waitForRefillSeconds = Math.max(1L, (probe.getNanosToWaitForRefill() + 999_999_999L) / 1_000_000_000L);
            throw new RateLimitExceededException(waitForRefillSeconds);
        }
    }

    private Bucket createBucket(OperationType operationType) {
        long capacity = operationType.getCapacityPerMinute();
        return Bucket.builder()
                .addLimit(limit -> limit.capacity(capacity).refillGreedy(capacity, Duration.ofMinutes(1)))
                .build();
    }
}
