package com.verification.coupons.service;

import com.verification.coupons.config.AppProperties;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

/**
 * Limitation simple du nombre de requetes par adresse IP sur une fenetre glissante d'une minute.
 */
@Service
public class RateLimitService {

    private final AppProperties appProperties;
    private final Map<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public RateLimitService(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public boolean autoriserRequete(String clientKey) {
        if (!appProperties.getRateLimit().isEnabled()) {
            return true;
        }

        long currentMinute = Instant.now().getEpochSecond() / 60;
        String key = (clientKey == null || clientKey.isBlank()) ? "unknown" : clientKey;

        WindowCounter counter = counters.compute(key, (k, existing) -> {
            if (existing == null || existing.minute != currentMinute) {
                return new WindowCounter(currentMinute);
            }
            return existing;
        });

        return counter.count.incrementAndGet() <= appProperties.getRateLimit().getMaxRequestsPerMinute();
    }

    private static final class WindowCounter {
        private final long minute;
        private final AtomicInteger count = new AtomicInteger(0);

        private WindowCounter(long minute) {
            this.minute = minute;
        }
    }
}
