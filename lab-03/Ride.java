public class Ride {
    private static int nextId = 1;
    private Driver driver;
    private String riderName;
    private double fare;
    private int id;

    public Ride(Driver driver, String riderName, double fare) {
        this.driver = driver;
        this.riderName = riderName;
        this.fare = fare;
        this.id = nextId;
        nextId++;
    }

    public Driver getDriver() { return this.driver; }
    public String getRiderName() { return this.riderName; }
    public double getFare() { return this.fare; }
    public int getId() { return this.id; }

    public String toString() {
        return String.format("Ride #%d: %s with %s | $%.2f",
                              this.id, this.riderName, this.driver.getName(), this.fare);
    }
}
