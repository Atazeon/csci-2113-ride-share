public class RideShare {
    private MyArrayList<Driver> drivers = new MyArrayList<>();
    private MyArrayList<Rider> riders = new MyArrayList<>();
    private MyArrayList<Ride> rides = new MyArrayList<>();
    private MyArrayList<Ride> waitlist = new MyArrayList<>();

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

    public MyArrayList<Vehicle> allVehicles() {
        MyArrayList<Vehicle> vehicles = new MyArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            vehicles.add(drivers.get(i).getVehicle());
        }
        return vehicles;
    }

    public Driver findDriver(int id) throws UserNotFoundException {
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).getId() == id) {
                return drivers.get(i);
            }
        }
        throw new UserNotFoundException("No driver with id " + id);
    }

    public Rider findRider(int id) throws UserNotFoundException {
        for (int i = 0; i < riders.size(); i++) {
            if (riders.get(i).getId() == id) {
                return riders.get(i);
            }
        }
        throw new UserNotFoundException("No rider with id " + id);
    }

    public MyArrayList<Driver> availableDrivers() {
        MyArrayList<Driver> available = new MyArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).isAvailable()) {
                available.add(drivers.get(i));
            }
        }
        return available;
    }

    public Ride bookRide(Ride ride) {
        if (ride.getDriver() != null) {
            return null;
        }
        for (int i = 0; i < waitlist.size(); i++) {
            if (waitlist.get(i) == ride) {
                return null;
            }
        }
        Driver best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < drivers.size(); i++) {
            Driver candidate = drivers.get(i);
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
            waitlist.add(ride);
            return null;
        }
        return recordBooking(ride, best);
    }

    private Ride recordBooking(Ride ride, Driver driver) {
        ride.assignDriver(driver);
        driver.setAvailable(false);
        rides.add(ride);
        return ride;
    }

    public Ride serveWaitlist(Driver driver) {
        for (int i = 0; i < waitlist.size(); i++) {
            Ride ride = waitlist.get(i);
            if (ride.canBeServedBy(driver)) {
                waitlist.remove(i);
                return recordBooking(ride, driver);
            }
        }
        return null;
    }

    public Ride toggleAvailability(Driver driver) {
        driver.setAvailable(!driver.isAvailable());
        return serveWaitlist(driver);
    }

    public MyArrayList<Ride> allRides() {
        MyArrayList<Ride> booked = new MyArrayList<>();
        booked.addAll(rides);
        return booked;
    }

    public Ride completeRide(int rideId) throws RideNotInProgressException {
        for (int i = 0; i < rides.size(); i++) {
            Ride ride = rides.get(i);
            if (ride.getId() == rideId && !ride.isCompleted()) {
                ride.complete();
                Driver driver = ride.getDriver();
                driver.setZone(ride.getDropoffZone());
                driver.setAvailable(true);
                return ride;
            }
        }
        throw new RideNotInProgressException("Ride #" + rideId + " is not in progress");
    }

    public MyArrayList<Ride> allWaitingRides() {
        MyArrayList<Ride> waiting = new MyArrayList<>();
        waiting.addAll(waitlist);
        return waiting;
    }

    private static final double STARTING_RATING = 5.0;

    public Driver signUpDriver(String name, int zone, String plate, int seats, boolean luxury) {
        if (zone < 0 || zone >= zoneCount()) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, true, STARTING_RATING, vehicle);
        drivers.add(driver);
        serveWaitlist(driver);
        return driver;
    }
    public Rider signUpRider(String name) {
        Rider rider = new Rider(name, STARTING_RATING);
        riders.add(rider);
        return rider;
    }
    public MyArrayList<User> allUsers() {
        MyArrayList<User> users = new MyArrayList<>();
        users.addAll(drivers);
        users.addAll(riders);
        return users;
    }
}
