//represents a standard ride with its own fare
public class StandardRide extends Ride {
    //constructor passes the rider, pickup zone, destination zone, and party size to ride
    public StandardRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    //returns whether the driver is available and has a vehicle with enough seats
    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver);
    }

    //returns the standard fare of 2.50 dollars plus 1.25 dollars per mile
    @Override
    public double fare(int miles) {
        return 2.50 + 1.25 * miles;
    }

    //returns Standard as the ride type
    @Override
    protected String typeName() { return "Standard"; }

    //returns the ride description created by the parent class
    @Override
    public String toString() {
        return super.toString();
    }
}
