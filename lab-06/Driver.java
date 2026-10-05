public class Driver extends User {
    private int zone;
    private boolean available;
    private Vehicle vehicle;

    public Driver(String name, int zone, boolean available, double rating, Vehicle vehicle) {
        super(name, rating);
        this.zone = zone;
        this.available = available;
        this.vehicle = vehicle;
    }

    public Driver(String name, int zone, boolean available, double rating) {
        this(name, zone, available, rating, null);
    }
    @Override
    public boolean equals(Object other) {
        if (other == this) {
            return true;
        }
        if (!(other instanceof Driver)) {
            return false;
        }
        Driver driver = (Driver) other;
        return (getName() == null
                ? driver.getName() == null
                : getName().equals(driver.getName()))
                && this.zone == driver.getZone();
    }

    @Override
    public int hashCode() {
        return 31 * (getName() == null ? 0 : getName().hashCode()) + this.zone;
    }

    public String toString() {
        String a = this.available ? "AVAILABLE" : "UNAVAILABLE";
        return String.format("Driver #%d %s | zone %d | %.1f | %s", getId(), getName(), this.zone, getRating(), a)
               + " | " + this.vehicle;
    }

    public int getZone() { return this.zone; }
    public void setZone(int zone) { this.zone = zone; }
    public boolean isAvailable() { return this.available; }
    public Vehicle getVehicle() { return this.vehicle; }
    public void setAvailable(boolean available) { this.available = available; }
}
