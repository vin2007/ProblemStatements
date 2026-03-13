import java.util.*;

public class Problem7 {

    // Trie Node
    static class TrieNode {
        HashMap<Character, TrieNode> children = new HashMap<>();
        boolean isEnd = false;
    }

    private TrieNode root = new TrieNode();

    // query -> frequency
    private HashMap<String, Integer> frequencyMap = new HashMap<>();

    // Insert query into Trie
    private void insertQuery(String query) {

        TrieNode node = root;

        for (char c : query.toCharArray()) {

            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }

        node.isEnd = true;
    }

    // Add query with frequency
    public void addQuery(String query, int freq) {

        frequencyMap.put(query, freq);
        insertQuery(query);
    }

    // Update frequency when user searches
    public void updateFrequency(String query) {

        int newFreq = frequencyMap.getOrDefault(query, 0) + 1;

        frequencyMap.put(query, newFreq);

        insertQuery(query);

        System.out.println(query + " → Frequency: " + newFreq);
    }

    // DFS to collect all queries from a prefix node
    private void collectQueries(TrieNode node, String prefix, List<String> results) {

        if (node.isEnd) {
            results.add(prefix);
        }

        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {

            collectQueries(entry.getValue(), prefix + entry.getKey(), results);
        }
    }

    // Search suggestions
    public void search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {

            if (!node.children.containsKey(c)) {
                System.out.println("No suggestions found");
                return;
            }

            node = node.children.get(c);
        }

        List<String> results = new ArrayList<>();

        collectQueries(node, prefix, results);

        // Min heap for top 10
        PriorityQueue<String> heap =
                new PriorityQueue<>(
                        (a, b) -> frequencyMap.get(a) - frequencyMap.get(b)
                );

        for (String query : results) {

            heap.offer(query);

            if (heap.size() > 10) {
                heap.poll();
            }
        }

        List<String> suggestions = new ArrayList<>();

        while (!heap.isEmpty()) {
            suggestions.add(heap.poll());
        }

        Collections.reverse(suggestions);

        System.out.println("Suggestions for \"" + prefix + "\":");

        int rank = 1;

        for (String s : suggestions) {

            System.out.println(rank + ". " + s +
                    " (" + frequencyMap.get(s) + " searches)");

            rank++;
        }
    }

    public static void main(String[] args) {

        Problem7 system = new Problem7();

        system.addQuery("java tutorial", 1234567);
        system.addQuery("javascript", 987654);
        system.addQuery("java download", 456789);
        system.addQuery("java 21 features", 1);
        system.addQuery("java hashmap", 300000);

        system.search("jav");

        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");

        system.search("java");
    }
}