import java.util.*;

public class Problem5_AnalyticsDashboard {

    private HashMap<String, Integer> pageViews = new HashMap<>();

    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    private HashMap<String, Integer> trafficSources = new HashMap<>();

    private List<PageViewEvent> eventLog = new ArrayList<>();

    static class PageViewEvent {
        String url;
        String userId;
        String source;
        long timestamp;

        PageViewEvent(String url, String userId, String source) {
            this.url = url;
            this.userId = userId;
            this.source = source;
            this.timestamp = System.currentTimeMillis();
        }
    }

    public void processEvent(String url, String userId, String source) {

        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        uniqueVisitors.computeIfAbsent(url, k -> new HashSet<>()).add(userId);

        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);

        eventLog.add(new PageViewEvent(url, userId, source));
    }

    public List<Map.Entry<String, Integer>> getTopPages(int n) {

        PriorityQueue<Map.Entry<String, Integer>> minHeap =
                new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            minHeap.offer(entry);
            if (minHeap.size() > n) {
                minHeap.poll();
            }
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>(minHeap);
        result.sort((a, b) -> b.getValue() - a.getValue());
        return result;
    }

    public void getDashboard() {
        System.out.println("\ngetDashboard() ->");

        System.out.println("  Top Pages:");
        List<Map.Entry<String, Integer>> topPages = getTopPages(5);
        int rank = 1;
        for (Map.Entry<String, Integer> entry : topPages) {
            String url = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.getOrDefault(url, new HashSet<>()).size();
            System.out.printf("    %d. %s - %,d views (%,d unique)%n", rank++, url, views, unique);
        }

        System.out.println("  Traffic Sources:");
        int totalEvents = eventLog.size();
        List<Map.Entry<String, Integer>> sources = new ArrayList<>(trafficSources.entrySet());
        sources.sort((a, b) -> b.getValue() - a.getValue());
        for (Map.Entry<String, Integer> entry : sources) {
            double pct = totalEvents > 0 ? (entry.getValue() * 100.0 / totalEvents) : 0;
            System.out.printf("    %s: %.0f%%%n", entry.getKey(), pct);
        }

        System.out.println("  Overall:");
        System.out.println("    Total Page Views: " + totalEvents);
        System.out.println("    Unique Pages Tracked: " + pageViews.size());
    }

    public void getPageStats(String url) {
        int views = pageViews.getOrDefault(url, 0);
        int unique = uniqueVisitors.getOrDefault(url, new HashSet<>()).size();
        System.out.printf("Stats for %s: %,d views, %,d unique visitors%n", url, views, unique);
    }

    public static void main(String[] args) {
        Problem5_AnalyticsDashboard dashboard = new Problem5_AnalyticsDashboard();

        System.out.println("=== Problem 5: Real-Time Analytics Dashboard ===\n");

        String[] pages = {
                "/article/breaking-news", "/sports/championship",
                "/tech/ai-update", "/politics/election", "/health/wellness"
        };
        String[] sources = {"google", "facebook", "direct", "twitter", "other"};

        Random rand = new Random(42);

        System.out.println("Processing 500 simulated page view events...");
        for (int i = 0; i < 500; i++) {
            String url = pages[rand.nextInt(pages.length)];
            String userId = "user_" + rand.nextInt(200);
            String source = sources[rand.nextInt(sources.length)];

            if (rand.nextDouble() < 0.35) url = "/article/breaking-news";
            if (rand.nextDouble() < 0.2) url = "/sports/championship";

            dashboard.processEvent(url, userId, source);
        }

        System.out.println("\nSample events:");
        System.out.println("processEvent({url: \"/article/breaking-news\", userId: \"user_123\", source: \"google\"})");
        dashboard.processEvent("/article/breaking-news", "user_123", "google");
        System.out.println("processEvent({url: \"/article/breaking-news\", userId: \"user_456\", source: \"facebook\"})");
        dashboard.processEvent("/article/breaking-news", "user_456", "facebook");

        dashboard.getDashboard();

        System.out.println();
        dashboard.getPageStats("/article/breaking-news");
    }
}
