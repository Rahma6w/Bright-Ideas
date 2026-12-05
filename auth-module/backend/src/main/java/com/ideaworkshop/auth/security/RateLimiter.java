package com.ideaworkshop.auth.security;

import com.ideaworkshop.auth.error.ApiException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Limitation de débit en mémoire, adaptée à une seule instance du serveur.
 * Avec plusieurs instances, la remplacer par un stockage partagé.
 */
@Component
public class RateLimiter {

    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
    private final Clock clock;

    public RateLimiter(Clock clock) {
        this.clock = clock;
    }

    public void check(String key, int maxAttempts) {
        Instant now = clock.instant();
        if (counters.size() > CLEANUP_THRESHOLD) {
            counters.values().removeIf(counter -> counter.resetsAt().isBefore(now));
        }
        Counter updated = counters.compute(key, (ignored, current) ->
                current == null || current.resetsAt().isBefore(now)
                        ? new Counter(1, now.plus(WINDOW))
                        : new Counter(current.attempts() + 1, current.resetsAt()));
        if (updated.attempts() > maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Too many attempts. Please wait a few minutes and try again.");
        }
    }

    public void reset(String key) {
        counters.remove(key);
    }

    private record Counter(int attempts, Instant resetsAt) {
    }
}
