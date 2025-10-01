package cloud.celonis.data.pipeline.challenge.orchestrator.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory sliding window rate limiter per client-id.
 * Window size: 60 seconds. Limit configurable via property:
 *   rate.limit.perClientPerMinute (default 120)
 */
@Component
public class ClientRateLimiter {

    private final long windowSeconds = 60L;
    private final int maxRequestsPerWindow;
    private final Map<String, Deque<Long>> clientToTimestamps = new ConcurrentHashMap<>();

    public ClientRateLimiter(
            @Value("${rate.limit.perClientPerMinute:120}") int maxRequestsPerMinute
    ) {
        this.maxRequestsPerWindow = Math.max(1, maxRequestsPerMinute);
    }

    /**
     * Attempts to acquire a token for the given client.
     * @return true if allowed, false if rate limited
     */
    public boolean tryAcquire(String clientId) {
        long nowSec = Instant.now().getEpochSecond();
        Deque<Long> deque = clientToTimestamps.computeIfAbsent(clientId, k -> new ArrayDeque<>());
        synchronized (deque) {
            pruneOld(deque, nowSec);
            if (deque.size() < maxRequestsPerWindow) {
                deque.addLast(nowSec);
                return true;
            }
            return false;
        }
    }

    /**
     * Returns seconds until next permitted request for the client.
     */
    public long retryAfterSeconds(String clientId) {
        long nowSec = Instant.now().getEpochSecond();
        Deque<Long> deque = clientToTimestamps.computeIfAbsent(clientId, k -> new ArrayDeque<>());
        synchronized (deque) {
            pruneOld(deque, nowSec);
            if (deque.size() < maxRequestsPerWindow) {
                return 0L;
            }
            Long oldest = deque.peekFirst();
            if (oldest == null) {
                return 0L;
            }
            long retryAt = (oldest + windowSeconds) - nowSec;
            return Math.max(1L, retryAt);
        }
    }

    private void pruneOld(Deque<Long> deque, long nowSec) {
        long threshold = nowSec - windowSeconds;
        while (!deque.isEmpty() && deque.peekFirst() <= threshold) {
            deque.removeFirst();
        }
    }
}


