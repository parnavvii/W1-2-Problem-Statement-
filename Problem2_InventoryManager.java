import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Problem2_InventoryManager {

    private ConcurrentHashMap<String, AtomicInteger> inventory = new ConcurrentHashMap<>();

    private HashMap<String, Queue<Integer>> waitingLists = new HashMap<>();

    private HashMap<String, List<Integer>> purchaseHistory = new HashMap<>();

    public Problem2_InventoryManager() {

        inventory.put("IPHONE15_256GB", new AtomicInteger(100));
        inventory.put("SAMSUNG_S24", new AtomicInteger(50));
        inventory.put("PIXEL_8", new AtomicInteger(75));

        waitingLists.put("IPHONE15_256GB", new LinkedList<>());
        waitingLists.put("SAMSUNG_S24", new LinkedList<>());
        waitingLists.put("PIXEL_8", new LinkedList<>());
    }

    public int checkStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        int count = (stock != null) ? stock.get() : 0;
        System.out.println("checkStock(\"" + productId + "\") -> " + count + " units available");
        return count;
    }

    public String purchaseItem(String productId, int userId) {
        AtomicInteger stock = inventory.get(productId);

        if (stock == null) {
            return "Product not found";
        }

        int current;
        do {
            current = stock.get();
            if (current <= 0) {

                Queue<Integer> waitList = waitingLists.get(productId);
                waitList.add(userId);
                int position = waitList.size();
                String msg = "purchaseItem(\"" + productId + "\", userId=" + userId +
                        ") -> Added to waiting list, position #" + position;
                System.out.println(msg);
                return msg;
            }
        } while (!stock.compareAndSet(current, current - 1));

        purchaseHistory.computeIfAbsent(productId, k -> new ArrayList<>()).add(userId);

        String msg = "purchaseItem(\"" + productId + "\", userId=" + userId +
                ") -> Success, " + stock.get() + " units remaining";
        System.out.println(msg);
        return msg;
    }

    public int getWaitingPosition(String productId, int userId) {
        Queue<Integer> waitList = waitingLists.get(productId);
        if (waitList == null) return -1;

        int pos = 1;
        for (int id : waitList) {
            if (id == userId) {
                System.out.println("User " + userId + " is at position #" + pos + " in waiting list");
                return pos;
            }
            pos++;
        }
        return -1;
    }

    public void getStatistics(String productId) {
        int sold = purchaseHistory.getOrDefault(productId, new ArrayList<>()).size();
        int waiting = waitingLists.getOrDefault(productId, new LinkedList<>()).size();
        int remaining = inventory.getOrDefault(productId, new AtomicInteger(0)).get();

        System.out.println("Stats for " + productId + ":");
        System.out.println("  Sold: " + sold + ", Remaining: " + remaining + ", Waiting: " + waiting);
    }

    public static void main(String[] args) {
        Problem2_InventoryManager manager = new Problem2_InventoryManager();

        System.out.println("=== Problem 2: Flash Sale Inventory Manager ===\n");

        manager.checkStock("IPHONE15_256GB");
        System.out.println();

        manager.purchaseItem("IPHONE15_256GB", 12345);
        manager.purchaseItem("IPHONE15_256GB", 67890);

        System.out.println();
        System.out.println("Simulating selling all 100 units...");

        for (int i = 1; i <= 98; i++) {
            manager.purchaseItem("IPHONE15_256GB", 10000 + i);
        }

        System.out.println();

        manager.purchaseItem("IPHONE15_256GB", 99999);
        manager.purchaseItem("IPHONE15_256GB", 88888);

        System.out.println();
        manager.checkStock("IPHONE15_256GB");

        System.out.println();
        manager.getStatistics("IPHONE15_256GB");
    }
}
