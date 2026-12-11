import java.util.ArrayList;
import java.util.List;

//stores and updates the shared server data while protecting it from changes by multiple threads at once
public class RideShare {
    //holds the drivers in sign up order
    private List<Driver> drivers = new ArrayList<>();
    //holds the riders in sign up order
    private List<Rider> riders = new ArrayList<>();
    //holds all rides in the order they were requested
    private List<Ride> rides = new ArrayList<>();

    //refers to the graph containing zones and their distances
    private final Graph graph;

    //constructor sets the graph used by the server model
    public RideShare(Graph graph) {
        this.graph = graph;
    }

    //returns the graph containing zones and their distances
    public Graph getGraph() { return graph; }

    //returns the rides fare using the shortest distance from pickup to destination
    public synchronized double fare(Ride ride) {
        return ride.fare(graph.shortestDistance(ride.getPickupZone(), ride.getDropoffZone()));
    }

    //returns a new list of drivers in sign up order
    public synchronized List<Driver> allDrivers() { return new ArrayList<>(drivers); }
    //returns a new list of riders in sign up order
    public synchronized List<Rider> allRiders() { return new ArrayList<>(riders); }

    //returns a new list of the drivers vehicles
    public synchronized List<Vehicle> allVehicles() {
        List<Vehicle> vehicles = new ArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            vehicles.add(drivers.get(i).getVehicle());
        }
        return vehicles;
    }

    //returns the driver with the given id or throws an error if none exists
    public synchronized Driver findDriver(int id) throws UserNotFoundException {
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).getId() == id) {
                return drivers.get(i);
            }
        }
        throw new UserNotFoundException("No driver with id " + id);
    }

    //returns the rider with the given id or throws an error if none exists
    public synchronized Rider findRider(int id) throws UserNotFoundException {
        for (int i = 0; i < riders.size(); i++) {
            if (riders.get(i).getId() == id) {
                return riders.get(i);
            }
        }
        throw new UserNotFoundException("No rider with id " + id);
    }

    //returns a new list of drivers whose availability is true
    public synchronized List<Driver> availableDrivers() {
        List<Driver> available = new ArrayList<>();
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).isAvailable()) {
                available.add(drivers.get(i));
            }
        }
        return available;
    }

    //checks the rider, active ride, route, type, and party size before creating a new open ride
    public synchronized Ride request(int riderId, String type, String pickup, String dropoff, int partySize)
            throws UserNotFoundException {
        Rider rider = findRider(riderId);
        if (activeRideFor(rider) != null) {
            throw new IllegalArgumentException("Rider has an active ride");
        }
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

    //returns a new list of open rides in request order
    public synchronized List<Ride> openRides() {
        List<Ride> open = new ArrayList<>();
        for (Ride ride : rides) {
            if (ride.getState().equals("OPEN")) open.add(ride);
        }
        return open;
    }

    //returns the open rides an available driver can serve and reach if the driver has no active ride
    public synchronized List<Ride> openRidesFor(Driver driver) {
        List<Ride> open = new ArrayList<>();
        if (!driver.isAvailable() || currentRide(driver) != null) return open;
        for (Ride ride : openRides()) {
            if (ride.canBeServedBy(driver) && canReachPickup(driver, ride)) open.add(ride);
        }
        return open;
    }

    //sets whether the driver is available
    public synchronized void setAvailable(Driver driver, boolean available) {
        driver.setAvailable(available);
    }

    //returns a new list of all rides in request order
    public synchronized List<Ride> allRides() {
        List<Ride> booked = new ArrayList<>();
        booked.addAll(rides);
        return booked;
    }

    //checks the name, plate, zone, and seats before creating a new driver
    public synchronized Driver signUpDriver(String name, String zone, String plate, int seats, boolean luxury) {
        //throws an error if the name is blank or contains a comma or line break
        validateName(name);
        //throws an error if the plate is blank or contains a comma or line break
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(name, zone, vehicle);
        drivers.add(driver);
        return driver;
    }
    //checks the name before creating a new rider
    public synchronized Rider signUpRider(String name) {
        //throws an error if the name is blank or contains a comma or line break
        validateName(name);
        Rider rider = new Rider(name);
        riders.add(rider);
        return rider;
    }
    //returns a new list containing the drivers followed by the riders
    public synchronized List<User> allUsers() {
        List<User> users = new ArrayList<>();
        users.addAll(drivers);
        users.addAll(riders);
        return users;
    }
    //throws an error if the name is blank or contains a comma or line break
    private void validateName(String name) {
        if (name == null || name.isBlank() || name.contains(",") || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Invalid name: " + name);
        }
    }

    //throws an error if the plate is blank or contains a comma or line break
    private void validatePlate(String plate) {
        if (plate == null || plate.isBlank() || plate.contains(",") || plate.contains("\n") || plate.contains("\r")) {
            throw new IllegalArgumentException("Invalid plate: " + plate);
        }
    }

    //throws an error if a driver or rider already has the given id
    private void checkId(int id) {
        for (User user : allUsers()) {
            if (user.getId() == id) {
                throw new IllegalArgumentException("Duplicate id: " + id);
            }
        }
    }

    //adds a driver loaded from a file after checking the id and driver information
    public synchronized Driver addDriver(int id, String name, String zone, String plate, int seats, boolean luxury) {
        //throws an error if a driver or rider already has the given id
        checkId(id);
        //throws an error if the name is blank or contains a comma or line break
        validateName(name);
        //throws an error if the plate is blank or contains a comma or line break
        validatePlate(plate);
        if (!graph.hasZone(zone)) {
            throw new IllegalArgumentException("Invalid zone: " + zone);
        }
        Vehicle vehicle = new Vehicle(plate, seats, luxury);
        Driver driver = new Driver(id, name, zone, vehicle);
        drivers.add(driver);
        return driver;
    }

    //adds a rider loaded from a file after checking the id and name
    public synchronized Rider addRider(int id, String name) {
        //throws an error if a driver or rider already has the given id
        checkId(id);
        //throws an error if the name is blank or contains a comma or line break
        validateName(name);
        Rider rider = new Rider(id, name);
        riders.add(rider);
        return rider;
    }
    //returns the ride with the given id or throws an error if none exists
    public synchronized Ride findRide(int id) {
        for (Ride ride : rides) {
            if (ride.getId() == id) return ride;
        }
        throw new IllegalArgumentException("No ride with id " + id);
    }

    //returns the drivers claimed ride or ride in progress or null if there is none
    public synchronized Ride currentRide(Driver driver) {
        for (Ride ride : rides) {
            if (ride.getDriver() == driver && !ride.isCompleted()) return ride;
        }
        return null;
    }

    //returns the riders active ride or null if there is none
    public synchronized Ride activeRideFor(Rider rider) {
        for (Ride ride : rides) {
            if (ride.getRider() == rider && !ride.isCompleted()) return ride;
        }
        return null;
    }

    //returns the riders rides in a new list with the newest first
    public synchronized List<Ride> ridesFor(Rider rider) {
        List<Ride> result = new ArrayList<>();
        for (int i = rides.size() - 1; i >= 0; i--) {
            if (rides.get(i).getRider() == rider) result.add(rides.get(i));
        }
        return result;
    }

    //returns the drivers completed rides in a new list with the newest first
    public synchronized List<Ride> completedRidesFor(Driver driver) {
        List<Ride> result = new ArrayList<>();
        for (int i = rides.size() - 1; i >= 0; i--) {
            Ride ride = rides.get(i);
            if (ride.getDriver() == driver && ride.isCompleted()) result.add(ride);
        }
        return result;
    }

    //returns whether a route connects the drivers current zone to the pickup zone
    private boolean canReachPickup(Driver driver, Ride ride) {
        try {
            graph.shortestDistance(driver.getZone(), ride.getPickupZone());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    //checks that the driver can claim the ride before assigning the driver to it
    public synchronized void claim(Driver driver, int rideId) {
        if (currentRide(driver) != null) throw new IllegalArgumentException("Driver has an active ride");
        if (!driver.isAvailable()) throw new IllegalArgumentException("Driver is unavailable");
        Ride ride = findRide(rideId);
        if (!ride.getState().equals("OPEN")) throw new IllegalArgumentException("Ride " + rideId + " is not open");
        if (!ride.canBeServedBy(driver) || !canReachPickup(driver, ride)) {
            throw new IllegalArgumentException("Driver cannot serve ride " + rideId);
        }
        ride.assignDriver(driver);
    }

    //starts the drivers claimed ride and moves the driver to the pickup zone
    public synchronized void start(Driver driver) {
        Ride ride = currentRide(driver);
        if (ride == null || !ride.getState().equals("CLAIMED")) {
            throw new IllegalArgumentException("No claimed ride");
        }
        ride.start();
        driver.setZone(ride.getPickupZone());
    }

    //completes the drivers ride in progress and moves the driver to the destination zone
    public synchronized void complete(Driver driver) {
        Ride ride = currentRide(driver);
        if (ride == null || !ride.getState().equals("IN_PROGRESS")) {
            throw new IllegalArgumentException("No ride in progress");
        }
        ride.complete();
        driver.setZone(ride.getDropoffZone());
    }

    //reopens a claimed ride or completes a ride in progress and makes the driver unavailable
    public synchronized void disconnect(Driver driver) {
        Ride ride = currentRide(driver);
        if (ride != null) {
            if (ride.getState().equals("CLAIMED")) ride.reopen();
            //completes the drivers ride in progress and moves the driver to the destination zone
            else complete(driver);
        }
        driver.setAvailable(false);
    }

    //checks the stars, ride ownership, and completed state before adding the rating to the other user
    public synchronized void rate(User user, int rideId, int stars) {
        if (stars < 1 || stars > 5) throw new IllegalArgumentException("Invalid rating: " + stars);
        Ride ride = findRide(rideId);
        if (user != ride.getDriver() && user != ride.getRider()) {
            throw new IllegalArgumentException("Ride " + rideId + " is not yours");
        }
        if (!ride.isCompleted()) throw new IllegalArgumentException("Ride " + rideId + " is not completed");
        if (user == ride.getDriver()) ride.getRider().addRating(stars);
        else ride.getDriver().addRating(stars);
    }
}
