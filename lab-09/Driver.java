public class Driver extends User {
    private String zone;
    private boolean available;
    private Vehicle vehicle;

    public Driver(String name, String zone, boolean available, double rating, Vehicle vehicle) {
        super(name, rating);
        this.zone = zone;
        this.available = available;
        this.vehicle = vehicle;
    }

    public Driver(String name, String zone, boolean available, double rating) {
        this(name, zone, available, rating, null);
    }
    public Driver(int id, String name, String zone, boolean available, double rating, Vehicle vehicle) {
        super(id, name, rating);
        this.zone = zone;
        this.available = available;
        this.vehicle = vehicle;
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
                && java.util.Objects.equals(this.zone, driver.getZone());
    }

    @Override
    public int hashCode() {
        return 31 * (getName() == null ? 0 : getName().hashCode()) + java.util.Objects.hashCode(this.zone);
    }

    public String toString() {
        String a = this.available ? "AVAILABLE" : "UNAVAILABLE";
        return String.format("Driver #%d %s | zone %s | %.1f | %s", getId(), getName(), this.zone, getRating(), a)
               + " | " + this.vehicle;
    }

    public String getZone() { return this.zone; }
    public void setZone(String zone) { this.zone = zone; }
    public boolean isAvailable() { return this.available; }
    public Vehicle getVehicle() { return this.vehicle; }
    public void setAvailable(boolean available) { this.available = available; }
}
