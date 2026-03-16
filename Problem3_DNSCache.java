import java.util.*;

public class Problem3_DNSCache {

    static class DNSEntry {
        String domain;
        String ipAddress;
        long createdAt;
        long ttlMillis;

        DNSEntry(String domain, String ipAddress, long ttlSeconds) {
            this.domain = domain;
            this.ipAddress = ipAddress;
            this.createdAt = System.currentTimeMillis();
            this.ttlMillis = ttlSeconds * 1000;
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createdAt > ttlMillis;
        }
    }

    private final int MAX_CACHE_SIZE;

    private LinkedHashMap<String, DNSEntry> cache;

    private int hits = 0;
    private int misses = 0;
    private int expirations = 0;
    private long totalLookupTime = 0;
    private int totalLookups = 0;

    private HashMap<String, String> upstreamDNS = new HashMap<>();

    public Problem3_DNSCache(int maxSize) {
        this.MAX_CACHE_SIZE = maxSize;

        this.cache = new LinkedHashMap<String, DNSEntry>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > MAX_CACHE_SIZE;
            }
        };

        upstreamDNS.put("google.com", "172.217.14.206");
        upstreamDNS.put("facebook.com", "157.240.221.35");
        upstreamDNS.put("github.com", "140.82.114.4");
        upstreamDNS.put("amazon.com", "205.251.242.103");
    }

    public String resolve(String domain) {
        long start = System.nanoTime();
        totalLookups++;

        DNSEntry entry = cache.get(domain);

        if (entry != null) {
            if (!entry.isExpired()) {

                hits++;
                long elapsed = (System.nanoTime() - start) / 1000;
                System.out.println("resolve(\"" + domain + "\") -> Cache HIT -> " +
                        entry.ipAddress + " (retrieved in " + elapsed + "µs)");
                totalLookupTime += elapsed;
                return entry.ipAddress;
            } else {

                expirations++;
                cache.remove(domain);
                System.out.println("resolve(\"" + domain + "\") -> Cache EXPIRED -> Querying upstream...");
            }
        } else {
            misses++;
        }

        String ip = queryUpstreamDNS(domain);
        if (ip != null) {
            long ttl = 300;
            cache.put(domain, new DNSEntry(domain, ip, ttl));
            long elapsed = (System.nanoTime() - start) / 1000;
            System.out.println("resolve(\"" + domain + "\") -> Cache MISS -> Queried upstream -> " +
                    ip + " (TTL: " + ttl + "s)");
            totalLookupTime += elapsed;
        } else {
            System.out.println("resolve(\"" + domain + "\") -> ERROR: Domain not found");
        }

        return ip;
    }

    private String queryUpstreamDNS(String domain) {
        return upstreamDNS.get(domain);
    }

    public void cleanExpiredEntries() {
        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, DNSEntry> entry : cache.entrySet()) {
            if (entry.getValue().isExpired()) {
                toRemove.add(entry.getKey());
            }
        }
        for (String key : toRemove) {
            cache.remove(key);
        }
        System.out.println("Cleaned " + toRemove.size() + " expired entries. Cache size: " + cache.size());
    }

    public void invalidate(String domain) {
        cache.remove(domain);
        System.out.println("Invalidated cache entry for: " + domain);
    }

    public void getCacheStats() {
        double hitRate = totalLookups > 0 ? (hits * 100.0 / totalLookups) : 0;
        double avgTime = totalLookups > 0 ? (totalLookupTime / (double) totalLookups) : 0;

        System.out.println("getCacheStats() ->");
        System.out.printf("  Hit Rate: %.1f%%, Misses: %d, Expirations: %d%n", hitRate, misses, expirations);
        System.out.printf("  Avg Lookup Time: %.1fµs, Cache Size: %d/%d%n", avgTime, cache.size(), MAX_CACHE_SIZE);
    }

    public static void main(String[] args) throws InterruptedException {
        Problem3_DNSCache dns = new Problem3_DNSCache(1000);

        System.out.println("=== Problem 3: DNS Cache with TTL ===\n");

        dns.resolve("google.com");
        System.out.println();

        dns.resolve("google.com");
        dns.resolve("google.com");
        System.out.println();

        dns.resolve("facebook.com");
        dns.resolve("github.com");
        dns.resolve("github.com");
        dns.resolve("amazon.com");
        System.out.println();

        dns.resolve("unknown-site.xyz");
        System.out.println();

        dns.getCacheStats();
        System.out.println();

        dns.invalidate("google.com");
        dns.resolve("google.com");
    }
}
