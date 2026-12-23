package com.affiliateLink.affiliate.internal.services;

import com.affiliateLink.affiliate.internal.config.AffiliateProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class PostbackRateLimiter {

    private record Window(long start, int count) {}

    private static final long WINDOW_MS = 60_000;

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;
    private final MeterRegistry meters;

    public PostbackRateLimiter(AffiliateProperties properties, MeterRegistry meters) {
        this.limit = properties.postbacksPerMinute();
        this.meters = meters;
    }

    // Returns 0 if the request is allowed, otherwise the seconds to wait
    public long tryAcquire(String advertiser) {
        long now = System.currentTimeMillis();
        long[] wait = {0};

        // compute() is atomic for one key: two requests can't read the same count
        windows.compute(advertiser, (key, window) -> {
            if (window == null || now - window.start() >= WINDOW_MS) {
                return new Window(now, 1);            // a new minute starts
            }
            if (window.count() >= limit) {
                wait[0] = Math.max(1, (WINDOW_MS - (now - window.start()) + 999) / 1000);
                return window;                        // limit reached: keep the window as it is
            }
            return new Window(window.start(), window.count() + 1);
        });
        if (wait[0] > 0) {
            meters.counter("affiliate.postbacks.limites").increment();
        }
        return wait[0];
    }
}