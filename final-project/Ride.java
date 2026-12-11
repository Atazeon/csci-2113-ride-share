//stores the information and state shared by all ride types
public abstract class Ride {
    //stores the next id to assign to a new ride
    private static int nextId = 1;
    //stores the rides id
    private int id;
    //refers to the rider who requested this ride
    private Rider rider;
    //stores the rides pickup zone
    private String pickupZone;
    //stores the rides destination zone
    private String dropoffZone;
    //stores the number of passengers in the ride
    private int partySize;
    //refers to the driver who claimed this ride or null if it is open
    private Driver driver;
    //stores the rides state and starts as OPEN
    private String state = "OPEN";

    //constructor checks the party size, assigns a new id, and stores the ride information
    public Ride(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        if (partySize < 1) {
            throw new IllegalArgumentException("Invalid party size: " + partySize);
        }
        this.id = nextId++;
        this.rider = rider;
        this.pickupZone = pickupZone;
        this.dropoffZone = dropoffZone;
        this.partySize = partySize;
    }

    //returns the rides id
    public int getId() { return id; }
    //returns the rider who requested the ride
    public Rider getRider() { return rider; }
    //returns the rides pickup zone
    public String getPickupZone() { return pickupZone; }
    //returns the rides destination zone
    public String getDropoffZone() { return dropoffZone; }
    //returns the number of passengers in the ride
    public int getPartySize() { return partySize; }
    //returns the driver assigned to the ride or null if it is open
    public Driver getDriver() { return driver; }
    //returns whether a driver is assigned to the ride
    public boolean isBooked() { return driver != null; }
    //returns the rides current state
    public String getState() { return state; }
    //returns whether the ride is completed
    public boolean isCompleted() { return state.equals("COMPLETED"); }

    //changes a claimed ride to in progress or throws an error if it is not claimed
    public void start() {
        if (!state.equals("CLAIMED")) {
            throw new IllegalStateException("No claimed ride");
        }
        state = "IN_PROGRESS";
    }

    //changes a ride in progress to completed or throws an error if it is not in progress
    public void complete() {
        if (!state.equals("IN_PROGRESS")) {
            throw new IllegalStateException("No ride in progress");
        }
        state = "COMPLETED";
    }

    //removes the driver from a claimed ride and changes it back to open
    void reopen() {
        if (!state.equals("CLAIMED")) {
            throw new IllegalStateException("Ride is not claimed");
        }
        driver = null;
        state = "OPEN";
    }

    //assigns a driver who can serve the open ride and changes its state to claimed
    void assignDriver(Driver driver) {
        if (!state.equals("OPEN") || !canBeServedBy(driver)) {
            throw new IllegalStateException("Ride cannot be assigned to this driver");
        }
        this.driver = driver;
        state = "CLAIMED";
    }

    //checks that the driver is available and has a vehicle with enough seats
    protected boolean hasAvailableSeats(Driver driver) {
        return driver != null && driver.isAvailable() && driver.getVehicle() != null
                && driver.getVehicle().getSeats() >= partySize;
    }

    //requires each ride type to define which drivers can serve it
    public abstract boolean canBeServedBy(Driver driver);
    //requires each ride type to calculate its fare using the given miles
    public abstract double fare(int miles);
    //requires each ride type to provide its name
    protected abstract String typeName();

    //returns a text description of the ride and its assigned driver if it has one
    @Override
    public String toString() {
        if (!isBooked()) {
            return String.format("Waiting (%s): %s | %s -> %s",
                    //requires each ride type to provide its name
                    typeName(), rider.getName(), pickupZone, dropoffZone);
        }
        return String.format("Ride #%d (%s): %s with %s | %s -> %s",
                //requires each ride type to provide its name
                id, typeName(), rider.getName(), driver.getName(), pickupZone, dropoffZone)
                + " | " + state;
    }
}
