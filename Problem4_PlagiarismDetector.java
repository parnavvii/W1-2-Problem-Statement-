import java.util.*;

public class Problem4_PlagiarismDetector {

    private static final int N_GRAM_SIZE = 5;
    private static final double SUSPICIOUS_THRESHOLD = 10.0;
    private static final double PLAGIARISM_THRESHOLD = 50.0;

    private HashMap<String, Set<String>> nGramIndex = new HashMap<>();

    private HashMap<String, String[]> documentWords = new HashMap<>();

    public void addDocument(String docId, String content) {
        String[] words = content.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+");
        documentWords.put(docId, words);

        List<String> nGrams = extractNGrams(words);
        for (String nGram : nGrams) {
            nGramIndex.computeIfAbsent(nGram, k -> new HashSet<>()).add(docId);
        }

        System.out.println("Indexed \"" + docId + "\" -> " + nGrams.size() + " n-grams extracted");
    }

    private List<String> extractNGrams(String[] words) {
        List<String> nGrams = new ArrayList<>();
        for (int i = 0; i <= words.length - N_GRAM_SIZE; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < i + N_GRAM_SIZE; j++) {
                if (j > i) sb.append(" ");
                sb.append(words[j]);
            }
            nGrams.add(sb.toString());
        }
        return nGrams;
    }

    public void analyzeDocument(String newDocId, String content) {
        System.out.println("\nanalyzeDocument(\"" + newDocId + "\")");

        String[] words = content.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+");
        List<String> nGrams = extractNGrams(words);

        System.out.println("-> Extracted " + nGrams.size() + " n-grams");

        HashMap<String, Integer> matchCounts = new HashMap<>();

        for (String nGram : nGrams) {
            Set<String> matchingDocs = nGramIndex.get(nGram);
            if (matchingDocs != null) {
                for (String docId : matchingDocs) {
                    matchCounts.put(docId, matchCounts.getOrDefault(docId, 0) + 1);
                }
            }
        }

        if (matchCounts.isEmpty()) {
            System.out.println("-> No matching documents found. Original content.");
            return;
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(matchCounts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        for (Map.Entry<String, Integer> entry : sorted) {
            String docId = entry.getKey();
            int matchCount = entry.getValue();
            double similarity = (matchCount * 100.0) / nGrams.size();

            String label;
            if (similarity >= PLAGIARISM_THRESHOLD) {
                label = "PLAGIARISM DETECTED";
            } else if (similarity >= SUSPICIOUS_THRESHOLD) {
                label = "suspicious";
            } else {
                label = "acceptable";
            }

            System.out.printf("-> Found %d matching n-grams with \"%s\"%n", matchCount, docId);
            System.out.printf("-> Similarity: %.1f%% (%s)%n", similarity, label);
        }
    }

    public double calculateSimilarity(String docId1, String docId2) {
        String[] words1 = documentWords.get(docId1);
        String[] words2 = documentWords.get(docId2);
        if (words1 == null || words2 == null) return 0;

        Set<String> ngrams1 = new HashSet<>(extractNGrams(words1));
        Set<String> ngrams2 = new HashSet<>(extractNGrams(words2));

        int intersection = 0;
        for (String ng : ngrams1) {
            if (ngrams2.contains(ng)) intersection++;
        }

        double similarity = (intersection * 100.0) / Math.max(ngrams1.size(), ngrams2.size());
        System.out.printf("Similarity between \"%s\" and \"%s\": %.1f%%%n", docId1, docId2, similarity);
        return similarity;
    }

    public static void main(String[] args) {
        Problem4_PlagiarismDetector detector = new Problem4_PlagiarismDetector();

        System.out.println("=== Problem 4: Plagiarism Detection System ===\n");

        String essay089 = "The industrial revolution was a period of major industrialization that took " +
                "place during the late 1700s and early 1800s. The industrial revolution began in " +
                "Britain and then spread throughout the world. It was a time of great change for " +
                "people everywhere. Many new inventions were created during this exciting time period.";

        String essay092 = "Artificial intelligence is transforming the world in remarkable ways every " +
                "single day of our lives. Machine learning algorithms are becoming more powerful and " +
                "sophisticated with each passing year. Deep learning models can now recognize images " +
                "and understand natural language with human-level accuracy in many domains.";

        detector.addDocument("essay_089.txt", essay089);
        detector.addDocument("essay_092.txt", essay092);

        String essay123 = "Artificial intelligence is transforming the world in remarkable ways every " +
                "single day of our lives. This technology is causing significant disruption across " +
                "multiple industries. Machine learning algorithms are becoming more powerful and " +
                "sophisticated with each passing year. We must adapt to these changes quickly.";

        detector.analyzeDocument("essay_123.txt", essay123);

        System.out.println();

        String essay124 = "Climate change poses a serious threat to biodiversity around the globe. " +
                "Scientists have been studying the effects of rising temperatures on ecosystems. " +
                "Many species are facing extinction due to habitat loss and changing conditions. " +
                "We must take urgent action to reduce carbon emissions and protect our planet.";

        detector.analyzeDocument("essay_124.txt", essay124);

        System.out.println();
        detector.calculateSimilarity("essay_089.txt", "essay_092.txt");
    }
}
