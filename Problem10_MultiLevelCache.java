import java.util.*;

public class Problem10_MultiLevelCache {

    static class VideoData {
        String videoId;
        String title;
        long sizeKB;

        VideoData(String videoId, String title, long sizeKB) {
            this.videoId = videoId;
            this.title = title;
            this.sizeKB = sizeKB;
        }

        @Override
        public String toString() {
            return "VideoData{id=" + videoId + ", title='" + title + "', size=" + sizeKB + "KB}";
        }
    }

    private final int L1_CAPACITY = 10;
    private LinkedHashMap<String, VideoData> l1Cache;

    private final int L2_CAPACITY = 50;
    private LinkedHashMap<String, String> l2Cache;

    private HashMap<String, VideoData> database = new HashMap<>();

    private HashMap<String, Integer> accessCount = new HashMap<>();

    private static final int L2_PROMOTION_THRESHOLD = 3;

    private int l1Hits = 0, l2Hits = 0, l3Hits = 0, totalRequests = 0;
    private long totalLatencyMs = 0;

    public Problem10_MultiLevelCache() {

        l1Cache = new LinkedHashMap<String, VideoData>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                if (size() > L1_CAPACITY) {
                    System.out.println("  [L1 Eviction] Evicting: " + eldest.getKey());

                    l2Cache.put(eldest.getKey(), "/ssd/videos/" + eldest.getKey() + ".mp4");
                    return true;
                }
                return false;
            }
        };

        l2Cache = new LinkedHashMap<String, String>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                if (size() > L2_CAPACITY) {
                    System.out.println("  [L2 Eviction] Evicting: " + eldest.getKey());
                    return true;
                }
                return false;
            }
        };

        for (int i = 1; i <= 200; i++) {
            String id = "video_" + i;
            database.put(id, new VideoData(id, "Movie Title " + i, 500 + i * 10L));
        }
    }

    public VideoData getVideo(String videoId) {
        totalRequests++;
        long start = System.currentTimeMillis();
        VideoData result = null;

        System.out.println("getVideo(\"" + videoId + "\")");

        if (l1Cache.containsKey(videoId)) {
            result = l1Cache.get(videoId);
            l1Hits++;
            long latency = 1;
            totalLatencyMs += latency;
            System.out.println("  -> L1 Cache HIT (" + latency + "ms)");
            updateAccessCount(videoId);
            return result;
        }
        System.out.println("  -> L1 Cache MISS");

        if (l2Cache.containsKey(videoId)) {
            String filePath = l2Cache.get(videoId);
            result = database.get(videoId);
            l2Hits++;
            long latency = 5;
            totalLatencyMs += latency;
            System.out.println("  -> L2 Cache HIT (" + latency + "ms) [" + filePath + "]");

            int count = updateAccessCount(videoId);
            if (count >= L2_PROMOTION_THRESHOLD) {
                l1Cache.put(videoId, result);
                System.out.println("  -> Promoted to L1 (access count: " + count + ")");
            }
            return result;
        }
        System.out.println("  -> L2 Cache MISS");

        result = database.get(videoId);
        if (result != null) {
            l3Hits++;
            long latency = 150;
            totalLatencyMs += latency;
            System.out.println("  -> L3 Database HIT (" + latency + "ms)");

            l2Cache.put(videoId, "/ssd/videos/" + videoId + ".mp4");
            System.out.println("  -> Added to L2 (access count: 1)");
            updateAccessCount(videoId);
        } else {
            System.out.println("  -> L3 Database MISS (video not found)");
        }

        return result;
    }

    private int updateAccessCount(String videoId) {
        int count = accessCount.getOrDefault(videoId, 0) + 1;
        accessCount.put(videoId, count);
        return count;
    }

    public void invalidate(String videoId) {
        boolean removedL1 = l1Cache.remove(videoId) != null;
        boolean removedL2 = l2Cache.remove(videoId) != null;
        accessCount.remove(videoId);
        System.out.println("invalidate(\"" + videoId + "\") -> " +
                "L1: " + (removedL1 ? "removed" : "not cached") +
                ", L2: " + (removedL2 ? "removed" : "not cached"));
    }

    public void getStatistics() {
        int total = l1Hits + l2Hits + l3Hits;
        int misses = totalRequests - total;

        System.out.println("getStatistics() ->");
        System.out.printf("  L1: Hit Rate %.0f%%, Avg Time: 1ms, Size: %d/%d%n",
                totalRequests > 0 ? (l1Hits * 100.0 / totalRequests) : 0, l1Cache.size(), L1_CAPACITY);
        System.out.printf("  L2: Hit Rate %.0f%%, Avg Time: 5ms, Size: %d/%d%n",
                totalRequests > 0 ? (l2Hits * 100.0 / totalRequests) : 0, l2Cache.size(), L2_CAPACITY);
        System.out.printf("  L3: Hit Rate %.0f%%, Avg Time: 150ms%n",
                totalRequests > 0 ? (l3Hits * 100.0 / totalRequests) : 0);
        System.out.printf("  Overall: Hit Rate %.0f%%, Avg Time: %.1fms, Total Requests: %d%n",
                totalRequests > 0 ? (total * 100.0 / totalRequests) : 0,
                totalRequests > 0 ? (totalLatencyMs * 1.0 / totalRequests) : 0,
                totalRequests);
    }

    public static void main(String[] args) {
        Problem10_MultiLevelCache cache = new Problem10_MultiLevelCache();

        System.out.println("=== Problem 10: Multi-Level Cache System ===\n");

        cache.getVideo("video_123");
        System.out.println();

        cache.getVideo("video_123");
        System.out.println();

        cache.getVideo("video_123");
        System.out.println();

        System.out.println("Second request after promotion:");
        cache.getVideo("video_123");
        System.out.println();

        cache.getVideo("video_999");
        System.out.println();

        System.out.println("Filling L1 cache to trigger eviction...");
        for (int i = 1; i <= 10; i++) {
            cache.getVideo("video_" + i);
        }
        System.out.println();

        cache.invalidate("video_123");
        System.out.println();
        cache.getVideo("video_123");
        System.out.println();

        cache.getStatistics();
    }
}
