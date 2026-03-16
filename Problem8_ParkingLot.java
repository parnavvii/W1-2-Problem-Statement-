import java.util.*;

public class Problem8_ParkingLot {

    enum SpotStatus { EMPTY, OCCUPIED, DELETED }

    static class ParkingSpot {
        SpotStatus status = SpotStatus.EMPTY;
        String licensePlate = null;
        long entryTime = 0;
        int probesUsed = 0;
    }

    private int capacity;
    private ParkingSpot[] spots;

    private int totalVehicles = 0;
    private int totalProbes = 0;
    private HashMap<Integer, Integer> hourlyTraffic = new HashMap<>();
    private static final double RATE_PER_HOUR = 5.0;

    public Problem8_ParkingLot(int capacity) {
        this.capacity = capacity;
        this.spots = new ParkingSpot[capacity];
        for (int i = 0; i < capacity; i++) {
            spots[i] = new ParkingSpot();
        }
    }

    private int hashLicensePlate(String plate) {
        int hash = 0;
        for (char c : plate.toCharArray()) {
            hash = (hash * 31 + c) % capacity;
        }
        return Math.abs(hash);
    }

    public int parkVehicle(String licensePlate) {
        if (getOccupancy() >= 0.9 * capacity) {
            System.out.println("WARNING: Parking lot almost full! (" +
                    String.format("%.0f", getOccupancy() * 100.0 / capacity) + "% full)");
        }

        int preferredSpot = hashLicensePlate(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;

        StringBuilder probeLog = new StringBuilder();
        probeLog.append("parkVehicle(\"").append(licensePlate).append("\") -> ");
        probeLog.append("Hashed to spot #").append(preferredSpot);

        while (spots[currentSpot].status == SpotStatus.OCCUPIED) {
            probeLog.append("... occupied");
            probes++;
            currentSpot = (currentSpot + 1) % capacity;

            if (probes == capacity) {
                System.out.println(probeLog + " -> PARKING LOT FULL");
                return -1;
            }
        }

        spots[currentSpot].status = SpotStatus.OCCUPIED;
        spots[currentSpot].licensePlate = licensePlate;
        spots[currentSpot].entryTime = System.currentTimeMillis();
        spots[currentSpot].probesUsed = probes;

        totalVehicles++;
        totalProbes += probes;

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        hourlyTraffic.put(hour, hourlyTraffic.getOrDefault(hour, 0) + 1);

        System.out.println(probeLog + " -> Assigned spot #" + currentSpot + " (" + probes + " probes)");
        return currentSpot;
    }

    public int findVehicle(String licensePlate) {
        int preferredSpot = hashLicensePlate(licensePlate);
        int currentSpot = preferredSpot;
        int probes = 0;

        while (spots[currentSpot].status != SpotStatus.EMPTY) {
            if (spots[currentSpot].status == SpotStatus.OCCUPIED &&
                    licensePlate.equals(spots[currentSpot].licensePlate)) {
                return currentSpot;
            }
            currentSpot = (currentSpot + 1) % capacity;
            probes++;
            if (probes == capacity) break;
        }
        return -1;
    }

    public void exitVehicle(String licensePlate) {
        int spot = findVehicle(licensePlate);
        if (spot == -1) {
            System.out.println("exitVehicle(\"" + licensePlate + "\") -> Vehicle not found");
            return;
        }

        long entryTime = spots[spot].entryTime;
        long exitTime = System.currentTimeMillis();
        double durationHours = Math.max(0.1, (exitTime - entryTime) / 3_600_000.0);
        double fee = durationHours * RATE_PER_HOUR;

        spots[spot].status = SpotStatus.DELETED;
        spots[spot].licensePlate = null;

        long durationMinutes = (long)(durationHours * 60);
        System.out.printf("exitVehicle(\"%s\") -> Spot #%d freed, Duration: %dh %dm, Fee: $%.2f%n",
                licensePlate, spot, durationMinutes / 60, durationMinutes % 60, fee);
    }

    private int getOccupancy() {
        int count = 0;
        for (ParkingSpot spot : spots) {
            if (spot.status == SpotStatus.OCCUPIED) count++;
        }
        return count;
    }

    public void getStatistics() {
        int occupied = getOccupancy();
        double occupancyPct = (occupied * 100.0) / capacity;
        double avgProbes = totalVehicles > 0 ? (totalProbes * 1.0 / totalVehicles) : 0;

        String peakHour = "N/A";
        int maxTraffic = 0;
        for (Map.Entry<Integer, Integer> entry : hourlyTraffic.entrySet()) {
            if (entry.getValue() > maxTraffic) {
                maxTraffic = entry.getValue();
                peakHour = entry.getKey() + "-" + (entry.getKey() + 1) + " (hour)";
            }
        }

        System.out.printf("getStatistics() -> Occupancy: %.0f%%, Avg Probes: %.1f, Total Parked: %d%n",
                occupancyPct, avgProbes, totalVehicles);
        System.out.println("  Capacity: " + capacity + ", Currently occupied: " + occupied);
    }

    public static void main(String[] args) throws InterruptedException {
        Problem8_ParkingLot lot = new Problem8_ParkingLot(500);

        System.out.println("=== Problem 8: Parking Lot with Open Addressing ===\n");

        lot.parkVehicle("ABC-1234");
        lot.parkVehicle("ABC-1235");
        lot.parkVehicle("XYZ-9999");
        lot.parkVehicle("DEF-5678");
        lot.parkVehicle("GHI-1111");

        System.out.println();

        Thread.sleep(100);

        lot.exitVehicle("ABC-1234");
        System.out.println();

        lot.parkVehicle("NEW-0001");

        System.out.println();

        System.out.println("Simulating filling 80% of lot...");
        Random rand = new Random(42);
        for (int i = 0; i < 394; i++) {
            String plate = String.format("%s-%04d",
                    new String[]{"AAA", "BBB", "CCC", "DDD"}[rand.nextInt(4)],
                    rand.nextInt(9999));
            lot.parkVehicle(plate);
        }

        System.out.println();
        lot.getStatistics();
    }
}
