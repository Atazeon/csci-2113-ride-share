import java.util.ArrayList;
import java.util.List;

public class RideShare {
    private List<Driver> drivers = new ArrayList<>();
    private List<Rider> riders = new ArrayList<>();
    private List<Ride> rides = new ArrayList<>();

    private final Graph graph;

    public RideShare(Graph graph) {
        this.graph = graph;
    }

    public Graph getGraph() { return graph; }

    public synchronized double fare(Ride ride) {
        return ride.fare(graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone()));
    }

    public synchronized List<Driver> allDrivers() { return new ArrayList<>(drivers); }
    public synchronized List<Rider> allRiders() { return new ArrayList<>(riders); }

    public synchronized List<Ride> ridesInProgress() {
        List<Ride> result = new ArrayList<>();
        for (Ride ride : rides) {
            if (ride.isBooked() && !ride.isCompleted()) result.add(ride);
        }
        return result;
    }

    public synchronized List<Vehicle> allVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            vehicles.add(drivers.get(i).getVehicle());
        }
        return vehicles;
    }

    public synchronized Driver findDriver(int id) throws UserNotFoundException {
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).getId() == id) {
                return drivers.get(i);
            }
        }
        throw new UserNotFoundException("No driver with id " + id);
    }

    public synchronized Rider findRider(int id) throws UserNotFoundException {
        for (int i = 0; i < riders.size(); i++) {
            if (riders.get(i).getId() == id) {
                return riders.get(i);
            }
        }
        throw new UserNotFoundException("No rider with id " + id);
    }

    public synchronized List<Driver> availableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).isAvailable()) {
                available.add(drivers.get(i));
            }
        }
        return available;
    }

    public synchronized Ride request(int riderId, String type, String pickup, String dropoff, int partySize)
            throws UserNotFoundException {
        Rider rider = findRider(riderId);
        graph.shortestDistance(pickup, dropoff);
        if (!"Standard".equals(type) && !"XL".equals(type) && !"Luxury".equals(type)) {
            throw new IllegalArgumentException("Invalid ride type: " + type);
        }
        if (partySize < 1) {
            throw new IllegalArgumentException("Invalid party size: " + partySize);
        }
        Ride ride;
        if (type.equals("Standard")) {
            ride = new StandardRide(rider, pickup, dropoff, partySize);
        } else if (type.equals("XL")) {
            ride = new XLRide(rider, pickup, dropoff, partySize);
        } else {
            ride = new LuxuryRide(rider, pickup, dropoff, partySize);
        }
        rides.add(ride);
        return ride;
    }

    public synchronized List<Ride> openRides() {
        List<Ride> open = new ArrayList<>();
        for (Ride ride : rides) {
            if (!ride.isBooked()) open.add(ride);
        }
        return open;
    }

    public synchronized List<Ride> openRidesFor(Driver driver) {
        List<Ride> open = new ArrayList<>();
        for (Ride ride : openRides()) {
            if (ride.canBeServedBy(driver)) open.add(ride);
        }
        return open;
    }

    public synchronized void setAvailable(Driver driver, boolean available) {
        driver.setAvailable(available);
    }

    public synchronized List<Ride> allRides() {
        List<Ride> booked = new ArrayList<>();
        booked.addAll(rides);
        return booked;
    }

    public synchronized Ride completeRide(int rideId) throws RideNotInProgressException {
        for (int i = 0; i < rides.size(); i++) {
            Ride ride = rides.get(i);
            if (ride.getId() == rideId && ride.isBooked() && !ride.isCompleted()) {
                ride.complete();
                Driver driver = ride.getDriver();
                driver.setZone(ride.getDropoffZone());
                driver.setAvailable(true);
                return ride;
            }
        }
        throw new RideNotInProgressException("Ride #" + rideId + " is not in progress");
    }

    private static final double STARTING_RATING = 5.0;

    public synchronized Driver signUpDriver(String name, String zone, String plate, int seats, boolean luxury) {
        validateName(name);
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, true, STARTING_RATING, vehicle);
        drivers.add(driver);
        return driver;
    }
    public synchronized Rider signUpRider(String name) {
        validateName(name);
        Rider rider = new Rider(name, STARTING_RATING);
        riders.add(rider);
        return rider;
    }
    public synchronized List<User> allUsers() {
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

    public synchronized Driver addDriver(int id, String name, String zone, String plate, int seats, boolean luxury) {
        checkId(id);
        validateName(name);
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(id, name, zone, true, STARTING_RATING, vehicle);
        drivers.add(driver);
        return driver;
    }

    public synchronized Rider addRider(int id, String name) {
        checkId(id);
        validateName(name);
        Rider rider = new Rider(id, name, STARTING_RATING);
        riders.add(rider);
        return rider;
    }
}
