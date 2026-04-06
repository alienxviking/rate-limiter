package ratelimiter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class SlidingWindowRateLimiter implements RateLimiter {
    private final int limit;
    private final long windowMillis;
    private final ConcurrentHashMap<String, WindowInfo> storage = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int limit, long windowMillis) {
        this.limit = limit;
        this.windowMillis = windowMillis;
    }

    @Override
    public boolean isAllowed(String key) {
        long now = System.currentTimeMillis();
        long windowId = now / windowMillis;

        WindowInfo info = storage.compute(key, (k, v) -> {
            if (v == null) return new WindowInfo(windowId);
            if (v.currentWindowId != windowId) {
                v.prevCount = (v.currentWindowId == windowId - 1) ? v.currentCount.get() : 0;
                v.currentCount.set(0);
                v.currentWindowId = windowId;
            }
            return v;
        });

        double weight = (double) (windowMillis - (now % windowMillis)) / windowMillis;
        double estimate = info.currentCount.get() + (info.prevCount * weight);

        if (estimate < limit) {
            info.currentCount.incrementAndGet();
            return true;
        }
        return false;
    }

    private static class WindowInfo {
        long currentWindowId;
        AtomicLong currentCount = new AtomicLong(0);
        long prevCount = 0;

        WindowInfo(long windowId) {
            this.currentWindowId = windowId;
        }
    }
}
