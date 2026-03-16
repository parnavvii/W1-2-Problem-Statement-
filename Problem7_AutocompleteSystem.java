import java.util.*;

public class Problem7_AutocompleteSystem {

    static class TrieNode {
        HashMap<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord = false;
        String fullWord = null;
    }

    private TrieNode root = new TrieNode();

    private HashMap<String, Integer> queryFrequency = new HashMap<>();

    private HashMap<String, List<String>> prefixCache = new HashMap<>();

    public void insertQuery(String query, int frequency) {
        query = query.toLowerCase();
        queryFrequency.put(query, queryFrequency.getOrDefault(query, 0) + frequency);

        TrieNode current = root;
        for (char c : query.toCharArray()) {
            current.children.putIfAbsent(c, new TrieNode());
            current = current.children.get(c);
        }
        current.isEndOfWord = true;
        current.fullWord = query;

        for (int i = 1; i <= query.length(); i++) {
            prefixCache.remove(query.substring(0, i));
        }
    }

    public void updateFrequency(String query) {
        query = query.toLowerCase();
        int oldFreq = queryFrequency.getOrDefault(query, 0);
        int newFreq = oldFreq + 1;
        queryFrequency.put(query, newFreq);

        if (!isInTrie(query)) {
            insertQuery(query, 1);
        } else {

            for (int i = 1; i <= query.length(); i++) {
                prefixCache.remove(query.substring(0, i));
            }
        }
        System.out.println("updateFrequency(\"" + query + "\") -> Frequency: " + oldFreq + " -> " + newFreq +
                (newFreq > oldFreq + 1 ? " (trending)" : ""));
    }

    private boolean isInTrie(String query) {
        TrieNode current = root;
        for (char c : query.toCharArray()) {
            if (!current.children.containsKey(c)) return false;
            current = current.children.get(c);
        }
        return current.isEndOfWord;
    }

    public List<String> search(String prefix, int topK) {
        prefix = prefix.toLowerCase();

        if (prefixCache.containsKey(prefix)) {
            System.out.println("search(\"" + prefix + "\") -> [Cached result]");
            return prefixCache.get(prefix);
        }

        TrieNode current = root;
        for (char c : prefix.toCharArray()) {
            if (!current.children.containsKey(c)) {
                System.out.println("search(\"" + prefix + "\") -> No suggestions found");
                return new ArrayList<>();
            }
            current = current.children.get(c);
        }

        List<String> allMatches = new ArrayList<>();
        collectAllWords(current, allMatches);

        PriorityQueue<String> minHeap = new PriorityQueue<>(
                Comparator.comparingInt(a -> queryFrequency.getOrDefault(a, 0))
        );

        for (String word : allMatches) {
            minHeap.offer(word);
            if (minHeap.size() > topK) {
                minHeap.poll();
            }
        }

        List<String> result = new ArrayList<>(minHeap);
        result.sort((a, b) -> queryFrequency.getOrDefault(b, 0) - queryFrequency.getOrDefault(a, 0));

        prefixCache.put(prefix, result);

        return result;
    }

    private void collectAllWords(TrieNode node, List<String> results) {
        if (node.isEndOfWord) {
            results.add(node.fullWord);
        }
        for (TrieNode child : node.children.values()) {
            collectAllWords(child, results);
        }
    }

    public void printSearch(String prefix) {
        List<String> suggestions = search(prefix, 10);
        System.out.println("search(\"" + prefix + "\") ->");
        if (suggestions.isEmpty()) {
            System.out.println("  No suggestions found.");
        } else {
            for (int i = 0; i < suggestions.size(); i++) {
                String query = suggestions.get(i);
                int freq = queryFrequency.getOrDefault(query, 0);
                System.out.printf("  %d. \"%s\" (%,d searches)%n", i + 1, query, freq);
            }
        }
    }

    public List<String> suggestCorrections(String typo) {
        List<String> corrections = new ArrayList<>();
        for (String query : queryFrequency.keySet()) {
            if (editDistance(typo.toLowerCase(), query) <= 1) {
                corrections.add(query);
            }
        }
        corrections.sort((a, b) -> queryFrequency.get(b) - queryFrequency.get(a));
        System.out.println("suggestCorrections(\"" + typo + "\") -> " + corrections);
        return corrections;
    }

    private int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ?
                        dp[i - 1][j - 1] :
                        1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
            }
        }
        return dp[a.length()][b.length()];
    }

    public static void main(String[] args) {
        Problem7_AutocompleteSystem ac = new Problem7_AutocompleteSystem();

        System.out.println("=== Problem 7: Autocomplete System ===\n");

        ac.insertQuery("java tutorial", 1_234_567);
        ac.insertQuery("javascript", 987_654);
        ac.insertQuery("java download", 456_789);
        ac.insertQuery("java 21 features", 123_456);
        ac.insertQuery("java interview questions", 98_765);
        ac.insertQuery("python tutorial", 2_000_000);
        ac.insertQuery("python download", 800_000);
        ac.insertQuery("python for beginners", 600_000);
        ac.insertQuery("javascript tutorial", 700_000);
        ac.insertQuery("javascript framework", 500_000);

        System.out.println("--- Prefix Search ---");
        ac.printSearch("jav");
        System.out.println();
        ac.printSearch("py");
        System.out.println();

        System.out.println("--- Frequency Update ---");
        ac.updateFrequency("java 21 features");
        ac.updateFrequency("java 21 features");
        System.out.println();

        System.out.println("--- Typo Correction ---");
        ac.suggestCorrections("javasript");
        ac.suggestCorrections("pyhton");

        System.out.println();

        System.out.println("--- Cache Demo ---");
        ac.printSearch("jav");
        ac.search("jav", 10);
    }
}
