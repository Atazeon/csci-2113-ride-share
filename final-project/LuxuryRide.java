//represents a luxury ride with its own driver requirements and fare
public class LuxuryRide extends Ride {
    //constructor passes the rider, pickup zone, destination zone, and party size to ride
    public LuxuryRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    //returns whether the driver is available and has enough seats in a luxury vehicle
    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().isLuxury();
    }

    //returns twice the standard fare with a minimum fare of 15 dollars
    @Override
    public double fare(int miles) {
        return Math.max(15.00, 2 * (2.50 + 1.25 * miles));
    }

    //returns Luxury as the ride type
    @Override
    protected String typeName() { return "Luxury"; }

    //returns the ride description created by the parent class
    @Override
    public String toString() {
        return super.toString();
    }
}
