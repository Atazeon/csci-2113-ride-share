import java.util.ArrayList;
import java.util.List;

public class RideShare {
    private List<Driver> drivers = new ArrayList<>();
    private List<Rider> riders = new ArrayList<>();
    private List<Ride> rides = new ArrayList<>();
    private List<Ride> waitlist = new ArrayList<>();

    private final Graph graph;

    public RideShare(Graph graph) {
        this.graph = graph;
    }

    public Graph getGraph() { return graph; }

    public double fare(Ride ride) {
        return ride.fare(graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone()));
    }

    public List<Driver> allDrivers() { return new ArrayList<>(drivers); }
    public List<Rider> allRiders() { return new ArrayList<>(riders); }

    public List<Ride> ridesInProgress() {
        List<Ride> result = new ArrayList<>();
        for (Ride ride : rides) {
            if (!ride.isCompleted()) result.add(ride);
        }
        return result;
    }

    public List<Vehicle> allVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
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

    public List<Driver> availableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).isAvailable()) {
                available.add(drivers.get(i));
            }
        }
        return available;
    }

    public boolean request(Ride ride) {
        graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone());
        if (ride.getDriver() != null) {
            return false;
        }
        for (int i = 0; i < waitlist.size(); i++) {
            if (waitlist.get(i) == ride) {
                return false;
            }
        }
        Driver best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < drivers.size(); i++) {
            Driver candidate = drivers.get(i);
            if (ride.canBeServedBy(candidate)) {
                int miles = graph.shortestDistance(ride.getPickupZone(), candidate.getZone());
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
            return false;
        }
        recordBooking(ride, best);
        return true;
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

    public List<Ride> allRides() {
        List<Ride> booked = new ArrayList<>();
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

    public List<Ride> waitlist() {
        List<Ride> waiting = new ArrayList<>();
        waiting.addAll(waitlist);
        return waiting;
    }

    private static final double STARTING_RATING = 5.0;

    public Driver signUpDriver(String name, String zone, String plate, int seats, boolean luxury) {
        validateName(name);
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, true, STARTING_RATING, vehicle);
        drivers.add(driver);
        serveWaitlist(driver);
        return driver;
    }
    public Rider signUpRider(String name) {
        validateName(name);
        Rider rider = new Rider(name, STARTING_RATING);
        riders.add(rider);
        return rider;
    }
    public List<User> allUsers() {
        List<User> users = new ArrayList<>();
        users.addAll(drivers);
        users.addAll(riders);
        return users;
    }
    private void validateName(String name) {
        if (name.contains(",")) {
            throw new IllegalArgumentException("Invalid name: " + name);
        }
    }

    private void validatePlate(String plate) {
        if (plate.contains(",")) {
            throw new IllegalArgumentException("Invalid plate: " + plate);
        }
    }

    private void checkId(int id) {
        for (User user : allUsers()) {
            if (user.getId() == id) {
                throw new IllegalArgumentException("Duplicate id: " + id);
            }
        }
    }

    public Driver addDriver(int id, String name, String zone, String plate, int seats, boolean luxury) {
        checkId(id);
        validateName(name);
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(id, name, zone, true, STARTING_RATING, vehicle);
        drivers.add(driver);
        serveWaitlist(driver);
        return driver;
    }

    public Rider addRider(int id, String name) {
        checkId(id);
        validateName(name);
        Rider rider = new Rider(id, name, STARTING_RATING);
        riders.add(rider);
        return rider;
    }
}
