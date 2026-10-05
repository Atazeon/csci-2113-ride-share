public abstract class Ride {
    private static int nextId = 1;
    private int id;
    private Rider rider;
    private int pickupZone;
    private int dropoffZone;
    private int partySize;
    private Driver driver;

    public Ride(Rider rider, int pickupZone, int dropoffZone, int partySize) {
        this.rider = rider;
        this.pickupZone = pickupZone;
        this.dropoffZone = dropoffZone;
        this.partySize = partySize;
    }

    public int getId() { return id; }
    public Rider getRider() { return rider; }
    public int getPickupZone() { return pickupZone; }
    public int getDropoffZone() { return dropoffZone; }
    public int getPartySize() { return partySize; }
    public Driver getDriver() { return driver; }
    public boolean isBooked() { return driver != null; }
    public int getMiles() { return RideShare.distance(pickupZone, dropoffZone); }

    void assignDriver(Driver driver) {
        if (this.driver != null || !canBeServedBy(driver)) {
            throw new IllegalStateException("Ride cannot be assigned to this driver");
        }
        this.driver = driver;
        this.id = nextId++;
    }

    protected boolean hasAvailableSeats(Driver driver) {
        return driver != null && driver.isAvailable() && driver.getVehicle() != null
                && driver.getVehicle().getSeats() >= partySize;
    }

    public abstract boolean canBeServedBy(Driver driver);
    public abstract double fare();
    protected abstract String typeName();

    @Override
    public String toString() {
        if (!isBooked()) {
            return String.format("Waiting (%s): %s | %d miles | $%.2f",
                    typeName(), rider.getName(), getMiles(), fare());
        }
        return String.format(
                "Ride #%d (%s): %s with %s | %d miles | $%.2f",
                id, typeName(), rider.getName(),
                driver == null ? "unassigned" : driver.getName(), getMiles(), fare());
    }
}
