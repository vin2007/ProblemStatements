import java.util.*;

public class Problem4 {

    // n-gram index: ngram -> set of document IDs
    private HashMap<String, Set<String>> ngramIndex = new HashMap<>();

    // document -> its n-grams
    private HashMap<String, List<String>> documentNgrams = new HashMap<>();

    private int N = 5; // 5-gram size

    // Break document into n-grams
    private List<String> generateNgrams(String text) {

        String[] words = text.toLowerCase().split("\\s+");
        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - N; i++) {

            StringBuilder gram = new StringBuilder();

            for (int j = 0; j < N; j++) {
                gram.append(words[i + j]).append(" ");
            }

            ngrams.add(gram.toString().trim());
        }

        return ngrams;
    }

    // Add document to database
    public void addDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);
        documentNgrams.put(docId, ngrams);

        for (String gram : ngrams) {

            ngramIndex.putIfAbsent(gram, new HashSet<>());
            ngramIndex.get(gram).add(docId);
        }
    }

    // Analyze new document
    public void analyzeDocument(String docId, String text) {

        List<String> ngrams = generateNgrams(text);

        System.out.println("Extracted " + ngrams.size() + " n-grams");

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : ngrams) {

            if (ngramIndex.containsKey(gram)) {

                for (String doc : ngramIndex.get(gram)) {

                    matchCount.put(doc, matchCount.getOrDefault(doc, 0) + 1);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {

            String otherDoc = entry.getKey();
            int matches = entry.getValue();

            double similarity = (matches * 100.0) / ngrams.size();

            System.out.println(
                    "Found " + matches +
                            " matching n-grams with \"" + otherDoc + "\""
            );

            System.out.println("Similarity: " + similarity + "%");

            if (similarity > 60) {
                System.out.println("PLAGIARISM DETECTED\n");
            } else if (similarity > 10) {
                System.out.println("Suspicious similarity\n");
            } else {
                System.out.println("Low similarity\n");
            }
        }
    }

    public static void main(String[] args) {

        Problem4 detector = new Problem4();

        // Existing essays
        detector.addDocument(
                "essay_089.txt",
                "machine learning is a field of artificial intelligence that focuses on algorithms that learn from data"
        );

        detector.addDocument(
                "essay_092.txt",
                "machine learning is a field of artificial intelligence that focuses on algorithms that learn from data and improve automatically"
        );

        // New essay submission
        detector.analyzeDocument(
                "essay_123.txt",
                "machine learning is a field of artificial intelligence that focuses on algorithms that learn from data"
        );
    }
}