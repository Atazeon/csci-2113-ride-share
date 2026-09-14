public class Driver {
    private static int nextId = 1;
    private int id;
    private String name;
    private int zone;
    private boolean available;
    private double rating;
    private Vehicle vehicle;

    public Driver(String name, int zone, boolean available, double rating, Vehicle vehicle) {
        this.name = name;
        this.zone = zone;
        this.available = available;
        this.setRating(rating);
        this.vehicle = vehicle;
        this.id = nextId;
        nextId++;
    }

    public Driver(String name, int zone, boolean available, double rating) {
        this(name, zone, available, rating, null);
    }

    public boolean equals(Driver other) {
        return this.name.equals(other.getName()) && this.zone == other.getZone();
    }

    public String toString() {
        String a = this.available ? "AVAILABLE" : "UNAVAILABLE";
        return String.format("%s | zone %d | %.1f | %s", this.name, this.zone, this.rating, a)
               + " | " + this.vehicle;
    }

    public String getName() { return this.name; }
    public int getZone() { return this.zone; }
    public boolean isAvailable() { return this.available; }
    public double getRating() { return this.rating; }
    public Vehicle getVehicle() { return this.vehicle; }
    public int getId() { return this.id; }
    public void setAvailable(boolean available) { this.available = available; }

    public void setRating(double rating) {
        if (rating < 0.0) {
            this.rating = 0.0;
        } else if (rating > 5.0) {
            this.rating = 5.0;
        } else {
            this.rating = rating;
        }
    }
}
