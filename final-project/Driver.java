//represents a driver with a current zone, availability, and vehicle
public class Driver extends User {
    //stores the drivers current zone
    private String zone;
    //tracks whether the driver is willing to accept rides
    private boolean available = true;
    //refers to the drivers vehicle
    private final Vehicle vehicle;

    //constructor used when signing up a new driver
    public Driver(String name, String zone, Vehicle vehicle) {
        super(name);
        this.zone = zone;
        this.vehicle = vehicle;
    }

    //constructor that creates a driver with an existing id
    public Driver(int id, String name, String zone, Vehicle vehicle) {
        super(id, name);
        this.zone = zone;
        this.vehicle = vehicle;
    }
    //returns the drivers current zone
    public String getZone() { return zone; }
    //changes the drivers current zone
    public void setZone(String zone) { this.zone = zone; }
    //returns whether the driver is willing to accept rides
    public boolean isAvailable() { return available; }
    //changes the availability status of driver
    public void setAvailable(boolean available) { this.available = available; }
    //returns the drivers vehicle
    public Vehicle getVehicle() { return vehicle; }
    //returns a text description with the drivers id and name
    @Override
    public String toString() { return "Driver #" + getId() + " " + getName(); }
}
