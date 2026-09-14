public class Dispatch {

    static Driver[] drivers = {
        new Driver("Ada",     3, true,  4.8, new Vehicle("DC-1001", 4)),
        new Driver("Grace",   1, false, 5.0, new Vehicle("DC-1002", 6)),
        new Driver("Linus",   4, true,  4.1, new Vehicle("DC-1003", 4)),
        new Driver("Ken",     1, true,  4.6, new Vehicle("DC-1004", 2)),
        new Driver("Barbara", 2, false, 4.9, new Vehicle("DC-1005", 4)),
        new Driver("Alan",    4, true,  4.4, new Vehicle("DC-1006", 7))
    };

    static int[][] distance = {
        { 0,  5,  9, 12, 14},
        { 5,  0,  6,  8, 11},
        { 9,  6,  0,  4,  7},
        {12,  8,  4,  0,  5},
        {14, 11,  7,  5,  0}
    };
    private static RideLog log = new RideLog();
    private static final double BASE_FARE = 2.5;
    private static final double FARE_RATE = 1.25;

    public static void main(String[] args) {
        printBoard();
        System.out.println("There are " + countAvailable());
        System.out.println("The average rating is " + averageRating());
        System.out.println("Grace's rating is " + ratingOf("Grace"));
        System.out.println(bestRatedAvailable());
        System.out.println(nearestAvailable(2));
        rate("Ken", 9.9);
        System.out.println(ratingOf("Ken"));   // 5.0

        Ride r1 = requestRide("Ana", 0, 4, 3);
        Ride r2 = requestRide("Ravi", 2, 0, 6);
        Ride r3 = requestRide("Sam", 1, 3, 8);
        Ride r4 = requestRide("Lee", 3, 3, 1);
        System.out.println(r1);
        System.out.println(r2);
        System.out.println(r3);
        System.out.println(r4);
        System.out.println(log.count());
        System.out.println(log.findMostExpensiveRide());
        System.out.println(log.findRide(drivers[0]));
        System.out.println(log.findRide(drivers[1]));
        printBoard();
    }

    static void printBoard() {
        int max = 0;
        for (Driver i : drivers) {
            max = Math.max(max, i.getName().length());
        }
        for (Driver i : drivers) {
            String a = i.isAvailable() ? "AVAILABLE" : "UNAVAILABLE";
            System.out.printf("%-" + max + "s | zone %d | %.1f | %-11s | %s%n",
                              i.getName(), i.getZone(), i.getRating(), a, i.getVehicle());
        }
    }

    static int countAvailable() {
        int count = 0;
        for (Driver i : drivers) {
            if (i.isAvailable()) { count++; }
        }
        return count;
    }

    static double averageRating() {
        double temp = 0;
        for (Driver i : drivers) {
            temp += i.getRating();
        }
        return temp / drivers.length;
    }

    static double ratingOf(String driverName) {
        for (Driver i : drivers) {
            if (i.getName().equals(driverName)) {
                return i.getRating();
            }
        }
        return -1.0;
    }

    static Driver bestRatedAvailable() {
        Driver best = null;
        for (Driver i : drivers) {
            if (i.isAvailable() && (best == null || i.getRating() > best.getRating())) {
                best = i;
            }
        }
        return best;
    }

    static Driver nearestAvailable(int riderZone) {
        Driver best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Driver i : drivers) {
            if (!i.isAvailable()) { continue; }
            int dist = distance[riderZone][i.getZone()];
            if (best == null || dist < bestDist
                || (dist == bestDist && i.getRating() > best.getRating())) {
                best = i;
                bestDist = dist;
            }
        }
        return best;
    }

    static void rate(String driverName, double newRating) {
        for (Driver i : drivers) {
            if (i.getName().equals(driverName)) {
                i.setRating(newRating);
            }
        }
    }

    static Driver nearestAvailableWithSeats(int riderZone, int partySize) {
        Driver best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Driver i : drivers) {
            if (!i.isAvailable() || i.getVehicle() == null || i.getVehicle().getSeats() < partySize) { continue; }
            int dist = distance[riderZone][i.getZone()];
            if (best == null || dist < bestDist
                || (dist == bestDist && i.getRating() > best.getRating())) {
                best = i;
                bestDist = dist;
            }
        }
        return best;
    }

    public static Ride requestRide(String riderName, int riderZone, int destZone, int partySize) {
        Driver driver = nearestAvailableWithSeats(riderZone, partySize);
        if (driver == null) {
            return null;
        }
        double fare = BASE_FARE + FARE_RATE * distance[riderZone][destZone];
        Ride newRide = new Ride(driver, riderName, fare);
        log.addRideRecord(newRide);
        driver.setAvailable(false);
        return newRide;
    }
}
