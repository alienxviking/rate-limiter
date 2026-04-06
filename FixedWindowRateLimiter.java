package ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class FixedWindowRateLimiter implements RateLimiter {
    private final int maxRequests;
    private final long windowSizeMillis;
    private final ConcurrentHashMap<String, WindowData> storage = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(int maxRequests, long windowSizeMillis) {
        this.maxRequests = maxRequests;
        this.windowSizeMillis = windowSizeMillis;
    }

    @Override
    public boolean isAllowed(String key) {
        long now = System.currentTimeMillis();
        long windowId = now / windowSizeMillis;

        WindowData data = storage.compute(key, (k, v) -> {
            if (v == null || v.windowId != windowId) {
                return new WindowData(windowId, 1);
            }
            return v;
        });

        if (data.count.get() <= maxRequests) {
            if (data.count.getAndIncrement() <= maxRequests) {
                return true;
            }
        }
        return false;
    }

    private static class WindowData {
        final long windowId;
        final AtomicLong count;

        WindowData(long windowId, long initialCount) {
            this.windowId = windowId;
            this.count = new AtomicLong(initialCount);
        }
    }
}
