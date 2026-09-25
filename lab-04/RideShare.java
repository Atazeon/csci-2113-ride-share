public class RideShare {
    private Driver[] drivers = new Driver[100];
    private int driverCount = 0;
    private Rider[] riders = new Rider[100];
    private int riderCount = 0;
    private Ride[] rides = new Ride[100];
    private int rideCount = 0;

    private static final int[][] DISTANCE = {
        {0, 5, 9, 12, 14},
        {5, 0, 6, 8, 11},
        {9, 6, 0, 4, 7},
        {12, 8, 4, 0, 5},
        {14, 11, 7, 5, 0}
    };

    public static int distance(int from, int to) {
        return DISTANCE[from][to];
    }

    public static int zoneCount() {
        return DISTANCE.length;
    }

    public Vehicle[] allVehicles() {
        Vehicle[] vehicles = new Vehicle[driverCount];
        for (int i = 0; i < driverCount; i++) {
            vehicles[i] = drivers[i].getVehicle();
        }
        return vehicles;
    }

    public Driver findDriver(int id) {
        for (int i = 0; i < driverCount; i++) {
            if (drivers[i].getId() == id) {
                return drivers[i];
            }
        }
        return null;
    }

    public Rider findRider(int id) {
        for (int i = 0; i < riderCount; i++) {
            if (riders[i].getId() == id) {
                return riders[i];
            }
        }
        return null;
    }

    public Driver[] availableDrivers() {
        int count = 0;
        for (int i = 0; i < driverCount; i++) {
            if (drivers[i].isAvailable()) {
                count++;
            }
        }
        Driver[] available = new Driver[count];
        int index = 0;
        for (int i = 0; i < driverCount; i++) {
            if (drivers[i].isAvailable()) {
                available[index++] = drivers[i];
            }
        }
        return available;
    }

    public Ride bookRide(Ride ride) {
        if (ride.getDriver() != null) {
            return null;
        }
        Driver best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < driverCount; i++) {
            Driver candidate = drivers[i];
            if (ride.canBeServedBy(candidate)) {
                int miles = distance(ride.getPickupZone(), candidate.getZone());
                if (best == null || miles < bestDistance
                        || (miles == bestDistance && candidate.getRating() > best.getRating())
                        || (miles == bestDistance && candidate.getRating() == best.getRating()
                            && candidate.getId() < best.getId())) {
                    best = candidate;
                    bestDistance = miles;
                }
            }
        }
        if (best == null) {
            return null;
        }
        if (rideCount == rides.length) {
            Ride[] expanded = new Ride[rides.length * 2];
            System.arraycopy(rides, 0, expanded, 0, rideCount);
            rides = expanded;
        }
        ride.assignDriver(best);
        best.setAvailable(false);
        rides[rideCount++] = ride;
        return ride;
    }

    public Ride[] allRides() {
        Ride[] booked = new Ride[rideCount];
        for (int i = 0; i < rideCount; i++) {
            booked[i] = rides[i];
        }
        return booked;
    }

    private static final double STARTING_RATING = 5.0;

    public Driver signUpDriver(String name, int zone, String plate, int seats, boolean luxury) {
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, true, STARTING_RATING, vehicle);
        drivers[driverCount] = driver;
        driverCount++;
        return driver;
    }
    public Rider signUpRider(String name) {
        riders[riderCount] = new Rider(name, STARTING_RATING);
        riderCount++;
        return riders[riderCount - 1];
    }
    public User[] allUsers() {
        User[] users = new User[driverCount + riderCount];
        for (int i = 0; i < driverCount; i++) {
            users[i] = drivers[i];
        }
        for (int i = 0; i < riderCount; i++) {
            users[driverCount + i] = riders[i];
        }
        return users;
    }
}
