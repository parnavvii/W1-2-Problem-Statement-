import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Problem6_RateLimiter {

    static class TokenBucket {
        int tokens;
        int maxTokens;
        int refillRate;
        long lastRefillTime;

        TokenBucket(int maxTokens, int refillRate) {
            this.tokens = maxTokens;
            this.maxTokens = maxTokens;
            this.refillRate = refillRate;
            this.lastRefillTime = System.currentTimeMillis();
        }

        void refill() {
            long now = System.currentTimeMillis();
            long elapsedMs = now - lastRefillTime;

            int tokensToAdd = (int) (elapsedMs * refillRate / 3_600_000.0);

            if (tokensToAdd > 0) {
                tokens = Math.min(maxTokens, tokens + tokensToAdd);
                lastRefillTime = now;
            }
        }

        long secondsUntilRefill() {
            if (tokens > 0) return 0;
            long msPerToken = 3_600_000L / refillRate;
            long now = System.currentTimeMillis();
            long elapsed = now - lastRefillTime;
            return Math.max(0, (msPerToken - elapsed) / 1000);
        }

        long secondsUntilReset() {
            long now = System.currentTimeMillis();
            long elapsed = (now - lastRefillTime) / 1000;
            return Math.max(0, 3600 - elapsed);
        }
    }

    private ConcurrentHashMap<String, TokenBucket> clientBuckets = new ConcurrentHashMap<>();
    private int defaultMaxTokens;
    private int defaultRefillRate;

    private HashMap<String, Integer> deniedRequests = new HashMap<>();

    public Problem6_RateLimiter(int maxRequestsPerHour) {
        this.defaultMaxTokens = maxRequestsPerHour;
        this.defaultRefillRate = maxRequestsPerHour;
    }

    public void registerClient(String clientId, int maxRequests) {
        clientBuckets.put(clientId, new TokenBucket(maxRequests, maxRequests));
        System.out.println("Registered client \"" + clientId + "\" with limit: " + maxRequests + " req/hour");
    }

    public boolean checkRateLimit(String clientId) {

        clientBuckets.putIfAbsent(clientId, new TokenBucket(defaultMaxTokens, defaultRefillRate));

        TokenBucket bucket = clientBuckets.get(clientId);
        synchronized (bucket) {
            bucket.refill();

            if (bucket.tokens > 0) {
                bucket.tokens--;
                System.out.println("checkRateLimit(clientId=\"" + clientId + "\") -> Allowed (" +
                        bucket.tokens + " requests remaining)");
                return true;
            } else {
                deniedRequests.put(clientId, deniedRequests.getOrDefault(clientId, 0) + 1);
                long retryAfter = bucket.secondsUntilReset();
                System.out.println("checkRateLimit(clientId=\"" + clientId + "\") -> Denied " +
                        "(0 requests remaining, retry after " + retryAfter + "s)");
                return false;
            }
        }
    }

    public void getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.get(clientId);
        if (bucket == null) {
            System.out.println("getRateLimitStatus(\"" + clientId + "\") -> Client not found");
            return;
        }
        bucket.refill();
        int used = bucket.maxTokens - bucket.tokens;
        long reset = System.currentTimeMillis() / 1000 + bucket.secondsUntilReset();
        System.out.println("getRateLimitStatus(\"" + clientId + "\") -> " +
                "{used: " + used + ", limit: " + bucket.maxTokens + ", reset: " + reset + "}");
    }

    public void getAnalytics() {
        System.out.println("Rate Limiter Analytics:");
        System.out.println("  Active clients: " + clientBuckets.size());
        System.out.println("  Clients with denied requests:");
        for (Map.Entry<String, Integer> entry : deniedRequests.entrySet()) {
            System.out.println("    " + entry.getKey() + ": " + entry.getValue() + " denials");
        }
    }

    public static void main(String[] args) throws InterruptedException {

        Problem6_RateLimiter limiter = new Problem6_RateLimiter(1000);

        System.out.println("=== Problem 6: Distributed Rate Limiter ===\n");

        limiter.registerClient("abc123", 5);
        limiter.registerClient("xyz789", 1000);
        System.out.println();

        for (int i = 0; i < 4; i++) {
            limiter.checkRateLimit("abc123");
        }
        System.out.println();

        limiter.checkRateLimit("abc123");

        limiter.checkRateLimit("abc123");
        limiter.checkRateLimit("abc123");
        System.out.println();

        limiter.getRateLimitStatus("abc123");
        limiter.getRateLimitStatus("xyz789");
        System.out.println();

        System.out.println("Different client (xyz789) - separate bucket:");
        limiter.checkRateLimit("xyz789");
        limiter.checkRateLimit("xyz789");
        System.out.println();

        limiter.getAnalytics();
    }
}
