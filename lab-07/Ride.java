public abstract class Ride {
    private static int nextId = 1;
    private int id;
    private Rider rider;
    private String pickupZone;
    private String dropoffZone;
    private int partySize;
    private Driver driver;
    private boolean completed;

    public Ride(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        if (partySize < 1) {
            throw new IllegalArgumentException("Invalid party size: " + partySize);
        }
        this.rider = rider;
        this.pickupZone = pickupZone;
        this.dropoffZone = dropoffZone;
        this.partySize = partySize;
    }

    public int getId() { return id; }
    public Rider getRider() { return rider; }
    public String getPickupZone() { return pickupZone; }
    public String getDropoffZone() { return dropoffZone; }
    public int getPartySize() { return partySize; }
    public Driver getDriver() { return driver; }
    public boolean isBooked() { return driver != null; }
    public boolean isCompleted() { return completed; }
    public void complete() { completed = true; }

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
    public abstract double fare(int miles);
    protected abstract String typeName();

    @Override
    public String toString() {
        if (!isBooked()) {
            return String.format("Waiting (%s): %s | %s -> %s",
                    typeName(), rider.getName(), pickupZone, dropoffZone);
        }
        return String.format("Ride #%d (%s): %s with %s | %s -> %s",
                id, typeName(), rider.getName(), driver.getName(), pickupZone, dropoffZone)
                + (completed ? " | COMPLETED" : "");
    }
}
