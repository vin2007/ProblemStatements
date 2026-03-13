import java.util.*;

public class Problem5 {

    // pageUrl -> visit count
    private HashMap<String, Integer> pageViews = new HashMap<>();

    // pageUrl -> unique users
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();

    // traffic source -> count
    private HashMap<String, Integer> trafficSources = new HashMap<>();

    // Process incoming page view event
    public synchronized void processEvent(String url, String userId, String source) {

        // Count page views
        pageViews.put(url, pageViews.getOrDefault(url, 0) + 1);

        // Track unique visitors
        uniqueVisitors.putIfAbsent(url, new HashSet<>());
        uniqueVisitors.get(url).add(userId);

        // Count traffic sources
        trafficSources.put(source, trafficSources.getOrDefault(source, 0) + 1);
    }

    // Get top N pages by views
    private List<Map.Entry<String, Integer>> getTopPages(int n) {

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>(Map.Entry.comparingByValue());

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {

            pq.offer(entry);

            if (pq.size() > n) {
                pq.poll();
            }
        }

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            result.add(pq.poll());
        }

        Collections.reverse(result);

        return result;
    }

    // Display dashboard
    public void getDashboard() {

        System.out.println("\n=== REAL TIME DASHBOARD ===\n");

        System.out.println("Top Pages:");

        List<Map.Entry<String, Integer>> topPages = getTopPages(10);

        int rank = 1;

        for (Map.Entry<String, Integer> entry : topPages) {

            String page = entry.getKey();
            int views = entry.getValue();

            int unique = uniqueVisitors.get(page).size();

            System.out.println(
                    rank + ". " + page +
                            " - " + views + " views (" +
                            unique + " unique)"
            );

            rank++;
        }

        System.out.println("\nTraffic Sources:");

        int totalTraffic = 0;

        for (int count : trafficSources.values()) {
            totalTraffic += count;
        }

        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {

            double percent = (entry.getValue() * 100.0) / totalTraffic;

            System.out.println(entry.getKey() + ": " + String.format("%.2f", percent) + "%");
        }
    }

    public static void main(String[] args) throws InterruptedException {

        Problem5 analytics = new Problem5();

        // Simulated page events
        analytics.processEvent("/article/breaking-news", "user_123", "google");
        analytics.processEvent("/article/breaking-news", "user_456", "facebook");
        analytics.processEvent("/sports/championship", "user_789", "google");
        analytics.processEvent("/sports/championship", "user_111", "direct");
        analytics.processEvent("/sports/championship", "user_222", "google");
        analytics.processEvent("/tech/ai", "user_333", "facebook");
        analytics.processEvent("/tech/ai", "user_123", "google");
        analytics.processEvent("/article/breaking-news", "user_999", "direct");

        // Dashboard updates every 5 seconds
        for (int i = 0; i < 3; i++) {

            analytics.getDashboard();

            Thread.sleep(5000);
        }
    }
}