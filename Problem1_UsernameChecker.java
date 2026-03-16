import java.util.*;

public class Problem1_UsernameChecker {

    private HashMap<String, Integer> registeredUsers = new HashMap<>();

    private HashMap<String, Integer> attemptFrequency = new HashMap<>();

    private int nextUserId = 1;

    public Problem1_UsernameChecker() {
        registeredUsers.put("john_doe", 1001);
        registeredUsers.put("admin", 1002);
        registeredUsers.put("superuser", 1003);
    }

    public boolean checkAvailability(String username) {

        attemptFrequency.put(username, attemptFrequency.getOrDefault(username, 0) + 1);

        boolean available = !registeredUsers.containsKey(username);
        System.out.println("checkAvailability(\"" + username + "\") -> " +
                (available ? "true (available)" : "false (already taken)"));
        return available;
    }

    public boolean registerUsername(String username) {
        if (checkAvailability(username)) {
            registeredUsers.put(username, nextUserId++);
            System.out.println("  Registered successfully with userId: " + (nextUserId - 1));
            return true;
        }
        return false;
    }

    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            String candidate = username + i;
            if (!registeredUsers.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }

        String dotVersion = username.replace("_", ".");
        if (!registeredUsers.containsKey(dotVersion) && !dotVersion.equals(username)) {
            suggestions.add(dotVersion);
        }

        String underscoreEnd = username + "_";
        if (!registeredUsers.containsKey(underscoreEnd)) {
            suggestions.add(underscoreEnd);
        }

        System.out.println("suggestAlternatives(\"" + username + "\") -> " + suggestions);
        return suggestions;
    }

    public String getMostAttempted() {
        String mostAttempted = null;
        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        System.out.println("getMostAttempted() -> \"" + mostAttempted + "\" (" + maxCount + " attempts)");
        return mostAttempted;
    }

    public static void main(String[] args) {
        Problem1_UsernameChecker checker = new Problem1_UsernameChecker();

        System.out.println("=== Problem 1: Username Availability Checker ===\n");

        for (int i = 0; i < 10; i++) checker.checkAvailability("admin");

        System.out.println();
        checker.checkAvailability("john_doe");
        checker.checkAvailability("jane_smith");

        System.out.println();
        checker.suggestAlternatives("john_doe");

        System.out.println();
        checker.getMostAttempted();

        System.out.println();
        checker.registerUsername("jane_smith");
        checker.checkAvailability("jane_smith");
    }
}
