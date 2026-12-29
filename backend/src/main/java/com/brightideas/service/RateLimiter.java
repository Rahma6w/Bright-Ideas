package com.brightideas.service;

/* Bright Ideas — Service métier (RateLimiter) implémentant les règles applicatives et validations. */
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory limit per 15 minutes, enough for a single server instance. */
@Component
/** Définition de class RateLimiter. */
public class RateLimiter {
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;
    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    /** Méthode check : exécute cette opération métier. */
    public void check(String key, int maxAttempts) {
        Instant now = Instant.now();
        if (counters.size() > CLEANUP_THRESHOLD) counters.values().removeIf(counter -> counter.resetsAt().isBefore(now));
        Counter updated = counters.compute(key, (ignored, current) -> current == null || current.resetsAt().isBefore(now)
            ? new Counter(1, now.plus(WINDOW)) : new Counter(current.attempts() + 1, current.resetsAt()));
        if (updated.attempts() > maxAttempts) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Please wait a few minutes and try again.");
    }
    public void reset(String key) { counters.remove(key); }

    /** Définition de record Counter. */
    private record Counter(int attempts, Instant resetsAt) { }
}
