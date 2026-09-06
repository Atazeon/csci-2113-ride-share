public class Dispatch {

    static Driver[] drivers = {
        new Driver("Ada",     3, true,  4.8),
        new Driver("Grace",   1, false, 5.0),
        new Driver("Linus",   4, true,  4.1),
        new Driver("Ken",     1, true,  4.6),
        new Driver("Barbara", 2, false, 4.9),
        new Driver("Alan",    4, true,  4.4)
    };

    // distance[a][b] = minutes to travel from zone a to zone b. Zones are 0-4.
    static int[][] distance = {
        { 0,  5,  9, 12, 14},
        { 5,  0,  6,  8, 11},
        { 9,  6,  0,  4,  7},
        {12,  8,  4,  0,  5},
        {14, 11,  7,  5,  0}
    };

    public static void main(String[] args) {
        printBoard();
        System.out.println("There are " + countAvailable());
        System.out.println("The average rating is " + averageRating());
        System.out.println("Grace's rating is " + ratingOf("Grace"));
        System.out.println(bestRatedAvailable());
        System.out.println(nearestAvailable(2));
        rate("Ken", 9.9);
        System.out.println(ratingOf("Ken"));   // 5.0
    }

    static void printBoard() {
        int max = 0;
        for (Driver i : drivers) {
            max = Math.max(max, i.getName().length());
        }
        for (Driver i : drivers) {
            String a = i.isAvailable() ? "AVAILABLE" : "UNAVAILABLE";
            System.out.printf("%-" + max + "s | zone %d | %.1f | %s%n",
                              i.getName(), i.getZone(), i.getRating(), a);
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
}