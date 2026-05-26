package com.Synergy.synergy.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {
    private static final Logger logger = LoggerFactory.getLogger(RateLimitService.class);

    private final Map<String, Bucket> signupBuckets = new ConcurrentHashMap<>();

    private final long AuthCapacity;
    private final long AuthRefillTokens;
    private final Duration AuthRefillDuration;


    public RateLimitService(
            @Value("${app.rateLimit.auth.capacity}") long capacity,
            @Value("${app.rateLimit.auth.refill.tokens}") long refillTokens,
            @Value("${app.rateLimit.auth.refill.duration}") Duration refillDuration
    ) {
        this.AuthCapacity = capacity;
        this.AuthRefillTokens = refillTokens;
        this.AuthRefillDuration = refillDuration;
    }

    private Bucket newBucket(long capacity, long refillTokens, Duration refillDuration) {
        Refill refill = Refill.greedy(refillTokens, refillDuration);
        Bandwidth limit = Bandwidth.classic(capacity, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    private Bucket resolveBucket(String ip, Map<String, Bucket> bucketMap,
                                 long capacity, long refillTokens, Duration refillDuration) {
        return bucketMap.computeIfAbsent(ip,
                k -> newBucket(capacity, refillTokens, refillDuration));
    }

    public boolean tryConsumeAuth(String ip) {
        Bucket bucket = resolveBucket(ip,
                signupBuckets, AuthCapacity, AuthRefillTokens, AuthRefillDuration);
        boolean consumed = bucket.tryConsume(1);
        logger.info("Signup rate limit for IP {}: consumed={}, available tokens={}",
                ip, consumed, bucket.getAvailableTokens());
        return consumed;
    }
}
