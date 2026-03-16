import java.util.*;

public class Problem9_FinancialTwoSum {

    static class Transaction {
        int id;
        double amount;
        String merchant;
        String account;
        String time;

        Transaction(int id, double amount, String merchant, String account, String time) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.time = time;
        }

        @Override
        public String toString() {
            return "{id:" + id + ", amount:$" + amount + ", merchant:\"" + merchant + "\", time:" + time + "}";
        }
    }

    private List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(int id, double amount, String merchant, String account, String time) {
        transactions.add(new Transaction(id, amount, merchant, account, time));
    }

    public List<int[]> findTwoSum(double target) {
        List<int[]> result = new ArrayList<>();

        HashMap<Double, Integer> seen = new HashMap<>();

        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (seen.containsKey(complement)) {
                result.add(new int[]{seen.get(complement), t.id});
            }
            seen.put(t.amount, t.id);
        }

        System.out.print("findTwoSum(target=" + target + ") -> ");
        if (result.isEmpty()) {
            System.out.println("No pairs found");
        } else {
            for (int[] pair : result) {
                System.out.print("[(id:" + pair[0] + ", id:" + pair[1] + ")] ");
            }
            System.out.println();
        }
        return result;
    }

    public List<int[]> findTwoSumWithWindow(double target, int windowMinutes) {
        List<int[]> result = new ArrayList<>();

        for (int i = 0; i < transactions.size(); i++) {
            for (int j = i + 1; j < transactions.size(); j++) {
                Transaction t1 = transactions.get(i);
                Transaction t2 = transactions.get(j);

                int mins1 = parseTimeToMinutes(t1.time);
                int mins2 = parseTimeToMinutes(t2.time);

                if (Math.abs(mins1 - mins2) <= windowMinutes) {
                    if (Math.abs(t1.amount + t2.amount - target) < 0.001) {
                        result.add(new int[]{t1.id, t2.id});
                    }
                }
            }
        }

        System.out.print("findTwoSumWithWindow(target=" + target + ", window=" + windowMinutes + "min) -> ");
        if (result.isEmpty()) {
            System.out.println("No pairs found within window");
        } else {
            for (int[] pair : result) {
                System.out.print("[(id:" + pair[0] + ", id:" + pair[1] + ")] ");
            }
            System.out.println();
        }
        return result;
    }

    private int parseTimeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        List<Double> amounts = new ArrayList<>();
        List<Integer> ids = new ArrayList<>();

        for (Transaction t : transactions) {
            amounts.add(t.amount);
            ids.add(t.id);
        }

        kSumHelper(amounts, ids, k, target, 0, new ArrayList<>(), new ArrayList<>(), result);

        System.out.print("findKSum(k=" + k + ", target=" + target + ") -> ");
        if (result.isEmpty()) {
            System.out.println("No combination found");
        } else {
            for (List<Integer> combo : result) {
                System.out.print("[" + combo + "] ");
            }
            System.out.println();
        }
        return result;
    }

    private void kSumHelper(List<Double> amounts, List<Integer> ids, int k, double target,
                             int start, List<Integer> current, List<Double> currentAmounts,
                             List<List<Integer>> result) {
        if (current.size() == k) {
            double sum = currentAmounts.stream().mapToDouble(Double::doubleValue).sum();
            if (Math.abs(sum - target) < 0.001) {
                result.add(new ArrayList<>(current));
            }
            return;
        }

        for (int i = start; i < amounts.size(); i++) {
            current.add(ids.get(i));
            currentAmounts.add(amounts.get(i));
            kSumHelper(amounts, ids, k, target, i + 1, current, currentAmounts, result);
            current.remove(current.size() - 1);
            currentAmounts.remove(currentAmounts.size() - 1);
        }
    }

    public void detectDuplicates() {

        HashMap<String, List<String>> grouped = new HashMap<>();
        HashMap<String, List<Integer>> groupedIds = new HashMap<>();

        for (Transaction t : transactions) {
            String key = t.amount + "_" + t.merchant;
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(t.account);
            groupedIds.computeIfAbsent(key, k -> new ArrayList<>()).add(t.id);
        }

        System.out.println("detectDuplicates() ->");
        boolean found = false;
        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            List<String> accounts = entry.getValue();
            Set<String> uniqueAccounts = new HashSet<>(accounts);
            if (accounts.size() > 1 && uniqueAccounts.size() > 1) {
                String[] parts = entry.getKey().split("_");
                System.out.println("  DUPLICATE: amount=$" + parts[0] +
                        ", merchant=\"" + parts[1] + "\", accounts=" + uniqueAccounts);
                found = true;
            }
        }
        if (!found) System.out.println("  No duplicates found");
    }

    public static void main(String[] args) {
        Problem9_FinancialTwoSum detector = new Problem9_FinancialTwoSum();

        System.out.println("=== Problem 9: Two-Sum Variants for Financial Transactions ===\n");

        detector.addTransaction(1, 500.0, "Store A", "acc1", "10:00");
        detector.addTransaction(2, 300.0, "Store B", "acc2", "10:15");
        detector.addTransaction(3, 200.0, "Store C", "acc3", "10:30");
        detector.addTransaction(4, 150.0, "Store D", "acc4", "14:00");
        detector.addTransaction(5, 350.0, "Store E", "acc5", "14:10");
        detector.addTransaction(6, 500.0, "Store A", "acc6", "10:05");

        System.out.println("Transactions:");
        for (Transaction t : detector.transactions) {
            System.out.println("  " + t);
        }
        System.out.println();

        detector.findTwoSum(500.0);
        detector.findTwoSum(1000.0);

        System.out.println();

        detector.findTwoSumWithWindow(500.0, 60);
        detector.findTwoSumWithWindow(500.0, 30);

        System.out.println();

        detector.findKSum(3, 1000.0);

        System.out.println();

        detector.detectDuplicates();
    }
}
