//represents an XL ride that requires a vehicle with at least six seats
public class XLRide extends Ride {
    //constructor passes the rider, pickup zone, destination zone, and party size to ride
    public XLRide(Rider rider, String pickupZone, String dropoffZone, int partySize) {
        super(rider, pickupZone, dropoffZone, partySize);
    }

    //returns whether the driver is available and has enough seats in a vehicle with at least six seats
    @Override
    public boolean canBeServedBy(Driver driver) {
        return hasAvailableSeats(driver) && driver.getVehicle().getSeats() >= 6;
    }

    //returns the XL fare of 3.50 dollars plus 1.75 dollars per mile
    @Override
    public double fare(int miles) {
        return 3.50 + 1.75 * miles;
    }

    //returns XL as the ride type
    @Override
    protected String typeName() { return "XL"; }

    //returns the ride description created by the parent class
    @Override
    public String toString() {
        return super.toString();
    }
}
