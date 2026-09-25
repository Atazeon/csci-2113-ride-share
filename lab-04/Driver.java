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

    public boolean equals(Driver other) {
        return getName().equals(other.getName()) && this.zone == other.getZone();
    }

    public String toString() {
        String a = this.available ? "AVAILABLE" : "UNAVAILABLE";
        return String.format("Driver #%d %s | zone %d | %.1f | %s", getId(), getName(), this.zone, getRating(), a)
               + " | " + this.vehicle;
    }

    public int getZone() { return this.zone; }
    public boolean isAvailable() { return this.available; }
    public Vehicle getVehicle() { return this.vehicle; }
    public void setAvailable(boolean available) { this.available = available; }
}

